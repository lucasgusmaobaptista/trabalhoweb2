package br.ufrrj.sgha.web;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String destino = "/discente";
        HttpSession session = request.getSession(false);
        if (session != null) {
            if (session.getAttribute("mandatoId") != null) {
                destino = "/comissao/login";
            }
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + destino);
    }
}