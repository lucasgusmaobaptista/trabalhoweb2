package br.ufrrj.sgha.web;

import java.io.IOException;
import java.time.LocalDate;

import br.ufrrj.sgha.dao.MandatoDAO;
import br.ufrrj.sgha.dao.SolicitacaoDAO;
import br.ufrrj.sgha.model.excecao.OperacaoInvalidaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/comissao/parecer")
public class ParecerComissaoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final MandatoDAO mandatoDAO = new MandatoDAO();
    private final SolicitacaoDAO solicitacaoDAO = new SolicitacaoDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long mandatoId = WebSupport.sessionId(request, "mandatoId");
        if (mandatoId == null) {
            response.sendRedirect(request.getContextPath() + "/comissao/login");
            return;
        }
        request.setCharacterEncoding("UTF-8");
        if (mandatoDAO.buscarVigentePorId(mandatoId, LocalDate.now()).isEmpty()) {
            request.getSession(false).removeAttribute("mandatoId");
            response.sendRedirect(request.getContextPath() + "/comissao/login");
            return;
        }

        try {
            Long solicitacaoId = Long.valueOf(request.getParameter("solicitacaoId"));
            String acao = request.getParameter("acao");

            solicitacaoDAO.operarComoMandato(solicitacaoId, mandatoId, (solicitacao, mandato) -> {
                if ("corrigir-nome".equals(acao)) {
                    solicitacao.corrigirNomeDocumento(mandato, request.getParameter("novoTituloDocumento"));
                } else if ("cancelar-admin".equals(acao)) {
                    solicitacao.cancelarAdministrativamente(mandato, request.getParameter("motivoCancelamento"));
                } else if ("restaurar".equals(acao)) {
                    solicitacao.restaurar(mandato);
                } else {
                    // Ação padrão: emitir parecer (e corrigir título se tiver sido alterado no mesmo formulário)
                    String novoTitulo = request.getParameter("tituloDocumentoEditado");
                    if (novoTitulo != null && !novoTitulo.isBlank()
                            && !novoTitulo.trim().equals(solicitacao.getTituloDocumento())) {
                        solicitacao.corrigirNomeDocumento(mandato, novoTitulo);
                    }
                    int horas = Integer.parseInt(request.getParameter("horasAprovadas"));
                    String observacaoPublica = request.getParameter("observacaoPublica");
                    String observacaoAdministrativa = request.getParameter("observacaoAdministrativa");
                    solicitacao.emitirParecer(mandato, horas, observacaoPublica, observacaoAdministrativa);
                }
            });

            response.sendRedirect(request.getContextPath() + "/comissao");
        } catch (IllegalArgumentException e) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST, "Dados inválidos na operação.");
        } catch (OperacaoInvalidaException e) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }
}