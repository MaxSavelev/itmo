package lab3;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ControllerServlet extends HttpServlet {
    static final String FORM_VIEW = "/WEB-INF/views/index.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        CheckHistory history = CheckHistory.find(request.getSession(false));
        if (history != null) {
            request.setAttribute("selectedRadius", history.getLastRadius());
        }
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (request.getParameter("x") == null && request.getParameter("y") == null
                && request.getParameter("r") == null) {
            doGet(request, response);
            return;
        }
        getServletContext().getNamedDispatcher("AreaCheckServlet").forward(request, response);
    }
}
