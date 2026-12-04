package br.ufrrj.sgha.web;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

final class WebSupport {

    private WebSupport() {
    }

    static Long sessionId(HttpServletRequest request, String attribute) {
        Object value = request.getSession(false) == null
                ? null
                : request.getSession(false).getAttribute(attribute);
        return value instanceof Number ? ((Number) value).longValue() : null;
    }

    static void render(HttpServletRequest request, HttpServletResponse response, String jspName)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/jsp/" + jspName).forward(request, response);
    }

    static void error(HttpServletRequest request, HttpServletResponse response, int status, String message)
            throws ServletException, IOException {
        response.setStatus(status);
        request.setAttribute("erroMensagem", message);
        render(request, response, "erro.jsp");
    }

    static String extensaoPermitida(Part part) {
        String nome = part.getSubmittedFileName();
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Selecione um comprovante.");
        }
        int ponto = nome.lastIndexOf('.');
        String extensao = ponto < 0 ? "" : nome.substring(ponto).toLowerCase(Locale.ROOT);
        if (!".pdf".equals(extensao) && !".png".equals(extensao)
                && !".jpg".equals(extensao) && !".jpeg".equals(extensao)) {
            throw new IllegalArgumentException("Formato inválido. Use PDF, PNG ou JPEG.");
        }
        return extensao;
    }

    static Path diretorioUploads() {
        String configurado = System.getenv("SGHA_UPLOAD_DIR");
        return configurado == null || configurado.isBlank()
                ? Path.of(System.getProperty("user.home"), "sgha-uploads").toAbsolutePath().normalize()
                : Path.of(configurado).toAbsolutePath().normalize();
    }
}