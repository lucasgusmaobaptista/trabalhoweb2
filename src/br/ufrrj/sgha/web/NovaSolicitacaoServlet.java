package br.ufrrj.sgha.web;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import br.ufrrj.sgha.dao.SolicitacaoDAO;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.model.enums.ComissaoDestino;
import br.ufrrj.sgha.model.enums.StatusSolicitacao;
import br.ufrrj.sgha.model.excecao.OperacaoInvalidaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

@WebServlet("/discente/solicitacoes/nova")
@MultipartConfig(maxFileSize = 50 * 1024 * 1024, maxRequestSize = 50 * 1024 * 1024)
public class NovaSolicitacaoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final SolicitacaoDAO solicitacaoDAO = new SolicitacaoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        Long discenteId = WebSupport.sessionId(request, "discenteId");
        if (discenteId == null) {
            response.sendRedirect(request.getContextPath() + "/discente");
            return;
        }

        String editarIdParam = request.getParameter("editarId");
        if (editarIdParam != null && !editarIdParam.isBlank()) {
            Solicitacao existente = solicitacaoDAO.buscarDetalhadaPorId(Long.valueOf(editarIdParam));
            if (existente == null || !existente.getDiscente().getId().equals(discenteId)
                    || existente.getStatus() != StatusSolicitacao.CRIADA) {
                WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST,
                        "Apenas solicitações no status CRIADA podem ser editadas.");
                return;
            }
            request.setAttribute("solicitacaoEdicao", existente);
        }

        request.setAttribute("comissoes", ComissaoDestino.values());
        WebSupport.render(request, response, "form_solicitacao.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        Long discenteId = (Long) request.getSession().getAttribute("discenteId");
	if (discenteId == null) {
            response.sendRedirect(request.getContextPath() + "/discente");
            return;
        }
        request.setCharacterEncoding("UTF-8");

        String editarIdParam = request.getParameter("editarId");
        boolean isEdicao = editarIdParam != null && !editarIdParam.isBlank();

        Part comprovante;
        try {
            comprovante = request.getPart("comprovante");
	} catch (IllegalStateException e) {
            WebSupport.error(request, response, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    "O comprovante excede o limite de 10 MB.");
            return;
        }

        boolean temArquivoNovo = comprovante != null && comprovante.getSize() > 0;
        if (!isEdicao && !temArquivoNovo) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Anexe um comprovante em PDF, PNG ou JPEG.");
            return;
        }

	long maxTamanhoBytes = 10L * 1024L * 1024L; // 10 MB
	if (comprovante.getSize() > maxTamanhoBytes) {
    	    request.setAttribute("erroMensagem", "O arquivo comprovante excede o limite máximo permitido de 10 MB.");
    	    request.getRequestDispatcher("/WEB-INF/jsp/erro.jsp").forward(request, response);
    	    return;
	}

        String titulo = request.getParameter("titulo");
        String horasInformadas = request.getParameter("horas");
        String comissaoInformada = request.getParameter("comissao");
        String observacao = request.getParameter("observacao");
        String modoSalvar = request.getParameter("modo"); // "rascunho" (CRIADA) ou "enviar" (ENVIADA)

        if (titulo == null || titulo.isBlank() || horasInformadas == null || comissaoInformada == null) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "Preencha todos os campos obrigatórios.");
            return;
        }

        int horas;
        ComissaoDestino comissao;
        try {
            horas = Integer.parseInt(horasInformadas);
            comissao = ComissaoDestino.valueOf(comissaoInformada);
        } catch (IllegalArgumentException e) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST, "Horas ou comissão inválidas.");
            return;
        }

        Path arquivoSalvo = null;
        try {
            if (temArquivoNovo) {
                String extensao = WebSupport.extensaoPermitida(comprovante);
                arquivoSalvo = WebSupport.diretorioUploads().resolve(UUID.randomUUID() + extensao).normalize();
                Files.createDirectories(arquivoSalvo.getParent());
                try (java.io.InputStream input = comprovante.getInputStream()) {
                    Files.copy(input, arquivoSalvo, StandardCopyOption.REPLACE_EXISTING);
                }
            }

            final String novoCaminho = arquivoSalvo != null ? arquivoSalvo.toString() : null;

            if (isEdicao) {
                Long solicitacaoId = Long.valueOf(editarIdParam);
                solicitacaoDAO.operarComoDiscente(solicitacaoId, discenteId, (solicitacao, discente) -> {
                    solicitacao.alterar(discente, titulo, novoCaminho, comissao, horas, observacao);
                    if ("enviar".equals(modoSalvar)) {
                        solicitacao.enviar(discente);
                    }
                });
            } else if ("rascunho".equals(modoSalvar)) {
                solicitacaoDAO.criarRascunho(discenteId, titulo, novoCaminho, comissao, horas, observacao);
            } else {
                solicitacaoDAO.criarEEnviar(discenteId, titulo, novoCaminho, comissao, horas, observacao);
            }

            response.sendRedirect(request.getContextPath() + "/discente/solicitacoes");
        } catch (IllegalArgumentException | OperacaoInvalidaException e) {
            if (arquivoSalvo != null) {
                Files.deleteIfExists(arquivoSalvo);
            }
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            if (arquivoSalvo != null) {
                try {
                    Files.deleteIfExists(arquivoSalvo);
                } catch (IOException cleanupError) {
                    e.addSuppressed(cleanupError);
                }
            }
            throw e;
        }
    }
}
