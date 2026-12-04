package br.ufrrj.sgha.web;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import br.ufrrj.sgha.dao.SolicitacaoDAO;
import br.ufrrj.sgha.model.Solicitacao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/comprovante")
public class ComprovanteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final SolicitacaoDAO solicitacaoDAO = new SolicitacaoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long discenteId = WebSupport.sessionId(request, "discenteId");
        Long mandatoId = WebSupport.sessionId(request, "mandatoId");
        if (discenteId == null && mandatoId == null) {
            response.sendRedirect(request.getContextPath() + "/discente");
            return;
        }

        String idParam = request.getParameter("solicitacaoId");
        if (idParam == null) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST, "Solicitação não informada.");
            return;
        }

        Solicitacao solicitacao = solicitacaoDAO.buscarDetalhadaPorId(Long.valueOf(idParam));
        if (solicitacao == null || solicitacao.getCaminhoArquivoComprovante() == null) {
            WebSupport.error(request, response, HttpServletResponse.SC_NOT_FOUND, "Comprovante não encontrado.");
            return;
        }

        if (mandatoId == null && !solicitacao.getDiscente().getId().equals(discenteId)) {
            WebSupport.error(request, response, HttpServletResponse.SC_FORBIDDEN, "Acesso negado ao comprovante.");
            return;
        }

        Path arquivo = Path.of(solicitacao.getCaminhoArquivoComprovante()).toAbsolutePath().normalize();
        if (!arquivo.startsWith(WebSupport.diretorioUploads()) || !Files.exists(arquivo)) {
            WebSupport.error(request, response, HttpServletResponse.SC_NOT_FOUND, "Arquivo físico não encontrado.");
            return;
        }

        String contentType = Files.probeContentType(arquivo);
        response.setContentType(contentType != null ? contentType : "application/octet-stream");
        response.setHeader("Content-Disposition", "inline; filename=\"" + arquivo.getFileName() + "\"");
        Files.copy(arquivo, response.getOutputStream());
    }
}