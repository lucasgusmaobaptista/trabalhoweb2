package br.ufrrj.sgha.web;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.ufrrj.sgha.dao.MandatoDAO;
import br.ufrrj.sgha.dao.SolicitacaoDAO;
import br.ufrrj.sgha.model.Mandato;
import br.ufrrj.sgha.model.Solicitacao;
import br.ufrrj.sgha.model.enums.PerfilFuncional;
import br.ufrrj.sgha.model.enums.StatusSolicitacao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/comissao")
public class PainelComissaoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final MandatoDAO mandatoDAO = new MandatoDAO();
    private final SolicitacaoDAO solicitacaoDAO = new SolicitacaoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long mandatoId = WebSupport.sessionId(request, "mandatoId");
        if (mandatoId == null) {
            response.sendRedirect(request.getContextPath() + "/comissao/login");
            return;
        }
        Mandato mandato = mandatoDAO.buscarVigentePorId(mandatoId, LocalDate.now()).orElse(null);
        if (mandato == null) {
            request.getSession(false).removeAttribute("mandatoId");
            response.sendRedirect(request.getContextPath() + "/comissao/login");
            return;
        }

        PerfilFuncional perfil = mandato.getPerfil();
        String busca = request.getParameter("busca");

        List<Solicitacao> todasDoSistema = solicitacaoDAO.listarTodasComDiscente();
        List<Solicitacao> solicitacoesExibidas;

        if (perfil == PerfilFuncional.SECRETARIO) {
            solicitacoesExibidas = solicitacaoDAO.pesquisarPorNomeOuMatricula(busca);
        } else if (perfil == PerfilFuncional.COORDENADOR) {
            solicitacoesExibidas = todasDoSistema;
        } else {
            solicitacoesExibidas = solicitacaoDAO.listarFilaDaComissao(perfil.getComissaoAtendida());
        }

        // Mapa de duplicidades cruzadas: para cada solicitação exibida, lista outras do mesmo aluno (em qualquer comissão)
        Map<Long, List<Solicitacao>> duplicidadesPorSolicitacao = new HashMap<>();
        for (Solicitacao atual : solicitacoesExibidas) {
            List<Solicitacao> semelhantes = new ArrayList<>();
            for (Solicitacao candidata : todasDoSistema) {
                if (!candidata.getId().equals(atual.getId())
                        && candidata.getStatus() != StatusSolicitacao.CRIADA
                        && atual.parecePossivelDuplicidadeDe(candidata)) {
                    semelhantes.add(candidata);
                }
            }
            if (!semelhantes.isEmpty()) {
                duplicidadesPorSolicitacao.put(atual.getId(), semelhantes);
            }
        }

        request.setAttribute("mandato", mandato);
        request.setAttribute("perfil", perfil);
        request.setAttribute("solicitacoes", solicitacoesExibidas);
        request.setAttribute("duplicidadesMap", duplicidadesPorSolicitacao);
        request.setAttribute("termoBusca", busca);
        WebSupport.render(request, response, "painel_comissao.jsp");
    }
}