package br.ufrrj.sgha.web;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import br.ufrrj.sgha.dao.SolicitacaoDAO;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.model.excecao.OperacaoInvalidaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/discente/solicitacoes/acao")
public class AcaoDiscenteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final SolicitacaoDAO solicitacaoDAO = new SolicitacaoDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long discenteId = WebSupport.sessionId(request, "discenteId");
        if (discenteId == null) {
            response.sendRedirect(request.getContextPath() + "/discente");
            return;
        }
        request.setCharacterEncoding("UTF-8");
        try {
            Long solicitacaoId = Long.valueOf(request.getParameter("solicitacaoId"));
            String action = request.getParameter("acao");

            if ("excluir".equals(action)) {
                Solicitacao alvo = solicitacaoDAO.buscarDetalhadaPorId(solicitacaoId);
                if (alvo == null || !alvo.getDiscente().getId().equals(discenteId)) {
                    throw new OperacaoInvalidaException("Solicitação não encontrada ou acesso negado.");
                }
                String caminhoArquivo = alvo.getCaminhoArquivoComprovante();
                solicitacaoDAO.excluirRascunho(solicitacaoId);
                if (caminhoArquivo != null) {
                    Files.deleteIfExists(Path.of(caminhoArquivo));
                }
            } else {
                solicitacaoDAO.operarComoDiscente(solicitacaoId, discenteId, (solicitacao, discente) -> {
                    switch (action) {
                        case "enviar":
                            solicitacao.enviar(discente);
                            break;
                        case "cancelar":
                            solicitacao.cancelar(discente);
                            break;
                        case "aceitar":
                            solicitacao.aceitar(discente);
                            break;
                        case "recurso":
                            solicitacao.abrirRecurso(discente, request.getParameter("justificativa"));
                            break;
                        case "recurso-colegiado":
                            solicitacao.acionarRecursoColegiado(discente, request.getParameter("justificativa"));
                            break;
                        default:
                            throw new IllegalArgumentException("Ação inválida.");
                    }
                });
            }
            response.sendRedirect(request.getContextPath() + "/discente/solicitacoes");
        } catch (IllegalArgumentException e) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST, "Solicitação ou ação inválida.");
        } catch (OperacaoInvalidaException e) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }
}