package br.ufrrj.sgha.web;

import java.io.IOException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import br.ufrrj.sgha.dao.DiscenteDAO;
import br.ufrrj.sgha.dao.SolicitacaoDAO;
import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.Parecer;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.model.enums.ComissaoDestino;
import br.ufrrj.sgha.model.enums.StatusSolicitacao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/discente/solicitacoes")
public class SolicitacoesDiscenteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final DiscenteDAO discenteDAO = new DiscenteDAO();
    private final SolicitacaoDAO solicitacaoDAO = new SolicitacaoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long discenteId = WebSupport.sessionId(request, "discenteId");
        if (discenteId == null) {
            response.sendRedirect(request.getContextPath() + "/discente");
            return;
        }

        Discente discente = discenteDAO.buscarPorId(discenteId);
        if (discente == null) {
            request.getSession(false).removeAttribute("discenteId");
            response.sendRedirect(request.getContextPath() + "/discente");
            return;
        }

        List<Solicitacao> solicitacoes = solicitacaoDAO.listarPorMatriculaDiscente(discente.getMatricula());

        int totalHorasAprovadas = 0;
        Map<ComissaoDestino, Integer> horasPorCategoria = new EnumMap<>(ComissaoDestino.class);
        for (ComissaoDestino c : ComissaoDestino.values()) {
            horasPorCategoria.put(c, 0);
        }
        for (Solicitacao s : solicitacoes) {
            if (s.getStatus() == StatusSolicitacao.CONCLUIDO || s.getStatus() == StatusSolicitacao.ACEITA) {
                Parecer ultimo = s.getUltimoParecer();
                if (ultimo != null) {
                    totalHorasAprovadas += ultimo.getHorasAprovadas();
                    horasPorCategoria.merge(s.getComissaoDestino(), ultimo.getHorasAprovadas(), Integer::sum);
                }
            }
        }

        request.setAttribute("discente", discente);
        request.setAttribute("solicitacoes", solicitacoes);
        request.setAttribute("totalHorasAprovadas", totalHorasAprovadas);
        request.setAttribute("horasPorCategoria", horasPorCategoria);
        WebSupport.render(request, response, "dashboard_discente.jsp");
    }
}