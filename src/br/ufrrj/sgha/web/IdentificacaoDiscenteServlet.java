package br.ufrrj.sgha.web;

import java.io.IOException;

import br.ufrrj.sgha.dao.DiscenteDAO;
import br.ufrrj.sgha.model.Discente;
import br.ufrrj.sgha.model.excecao.OperacaoInvalidaException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/discente")
public class IdentificacaoDiscenteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final DiscenteDAO discenteDAO = new DiscenteDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (WebSupport.sessionId(request, "discenteId") != null) {
            response.sendRedirect(request.getContextPath() + "/discente/solicitacoes");
            return;
        }
        WebSupport.render(request, response, "identificacao_discente.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String matricula = request.getParameter("matricula");
        String nome = request.getParameter("nome");
        if (matricula == null || matricula.isBlank()) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST, "Informe a matrícula.");
            return;
        }

        try {
            Discente discente = discenteDAO.buscarPorMatricula(matricula.trim()).orElse(null);
            if (discente == null) {
                if (nome == null || nome.isBlank()) {
                    WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST,
                            "Matrícula ainda não cadastrada. No primeiro acesso, informe também seu nome completo.");
                    return;
                }
                discente = discenteDAO.salvar(new Discente(nome, matricula));
            }
            request.getSession(true).setAttribute("discenteId", discente.getId());
            response.sendRedirect(request.getContextPath() + "/discente/solicitacoes");
        } catch (OperacaoInvalidaException e) {
            WebSupport.error(request, response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }
}