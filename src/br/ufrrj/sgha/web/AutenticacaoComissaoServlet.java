package br.ufrrj.sgha.web;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;

import br.ufrrj.sgha.dao.UsuarioServidorDAO;
import br.ufrrj.sgha.model.Mandato;
import br.ufrrj.sgha.model.UsuarioServidor;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/comissao/login")
public class AutenticacaoComissaoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UsuarioServidorDAO servidorDAO = new UsuarioServidorDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (WebSupport.sessionId(request, "mandatoId") != null) {
            response.sendRedirect(request.getContextPath() + "/comissao");
            return;
        }
        WebSupport.render(request, response, "login_comissao.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String login = request.getParameter("login");
        String senha = request.getParameter("senha");
        LocalDate hoje = LocalDate.now();
        Optional<UsuarioServidor> encontrado = login == null || senha == null
                ? Optional.empty()
                : servidorDAO.buscarComMandatoVigente(login.trim(), hoje);

        if (encontrado.isEmpty() || !encontrado.get().autenticar(login.trim(), senha, hoje)) {
            WebSupport.error(request, response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Credenciais inválidas ou servidor sem mandato ativo e vigente na data atual.");
            return;
        }

        UsuarioServidor servidor = encontrado.get();
        Mandato mandato = servidor.getMandatoVigenteEm(hoje).orElseThrow(
                () -> new IllegalStateException("A consulta retornou usuário sem mandato vigente."));
        request.getSession(true);
        request.changeSessionId();
        request.getSession(false).setAttribute("mandatoId", mandato.getId());
        request.getSession(false).setAttribute("servidorNome", servidor.getNomeCompleto());
        request.getSession(false).setAttribute("servidorPerfil", mandato.getPerfil().name());
        response.sendRedirect(request.getContextPath() + "/comissao");
    }
}