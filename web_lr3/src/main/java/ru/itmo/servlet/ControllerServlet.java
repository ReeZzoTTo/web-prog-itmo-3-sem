package ru.itmo.servlet;

import java.io.IOException;
import java.util.Map;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(
    name = "ControllerServlet",
    urlPatterns = "/api/*",
    loadOnStartup = 1
)
public class ControllerServlet extends HttpServlet {
    private static final Map<String, String> SERVLET_NAMES = Map.of(
        "/check", "AreaCheckServlet",
        "/history.csv", "HistoryExportServlet"
    );


    @Override
    protected void service(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws IOException, ServletException {
        String path = request.getPathInfo();

        String servletName = path == null ? null : SERVLET_NAMES.get(path);

        if (servletName == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        RequestDispatcher dispatcher = getServletContext().getNamedDispatcher(servletName);

        if (dispatcher == null) {
            throw new ServletException("Servlet not found: " + servletName);
        }

        request.setAttribute("controller", getServletName());

        dispatcher.forward(request, response);
    }
}