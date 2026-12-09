package lab3;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.regex.Pattern;

public class AreaCheckServlet extends HttpServlet {
    private static final String RESULT_VIEW = "/WEB-INF/views/result.jsp";
    private static final Pattern DECIMAL = Pattern.compile("[+-]?(?:[0-9]+(?:[.,][0-9]*)?|[.,][0-9]+)");
    private static final BigDecimal GRAPH_LIMIT = BigDecimal.valueOf(6);

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        CheckResult result;
        try {
            int radius = readRadius(request.getParameter("r"));
            request.setAttribute("selectedRadius", radius);
            boolean fromGraph = "graph".equals(request.getParameter("source"));
            BigDecimal x = readDecimal(request.getParameter("x"), "X");
            BigDecimal y = readDecimal(request.getParameter("y"), "Y");
            validateCoordinates(x, y, fromGraph);
            result = new CheckResult(x, y, radius, Area.contains(x, y, radius));
        } catch (IllegalArgumentException error) {
            request.setAttribute("error", error.getMessage());
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.getRequestDispatcher(ControllerServlet.FORM_VIEW).forward(request, response);
            return;
        }

        CheckHistory.getOrCreate(request.getSession()).add(result);
        request.setAttribute("result", result);
        request.getRequestDispatcher(RESULT_VIEW).forward(request, response);
    }

    private static int readRadius(String value) {
        if (value == null || !value.matches("[1-5]")) {
            throw new IllegalArgumentException("Выберите R от 1 до 5.");
        }
        return Integer.parseInt(value);
    }

    private static BigDecimal readDecimal(String value, String coordinate) {
        String number = value == null ? "" : value.trim();
        if (number.length() > 32 || !DECIMAL.matcher(number).matches()) {
            throw new IllegalArgumentException("Введите число для координаты " + coordinate + ".");
        }
        return new BigDecimal(number.replace(',', '.')).stripTrailingZeros();
    }

    private static void validateCoordinates(BigDecimal x, BigDecimal y, boolean fromGraph) {
        if (fromGraph) {
            if (x.abs().compareTo(GRAPH_LIMIT) > 0 || y.abs().compareTo(GRAPH_LIMIT) > 0) {
                throw new IllegalArgumentException("Точка должна находиться в пределах графика.");
            }
            return;
        }

        if (x.scale() > 0 || x.compareTo(BigDecimal.valueOf(-3)) < 0
                || x.compareTo(BigDecimal.valueOf(5)) > 0) {
            throw new IllegalArgumentException("Выберите целое X от −3 до 5.");
        }
        if (y.compareTo(BigDecimal.valueOf(-5)) <= 0 || y.compareTo(BigDecimal.valueOf(3)) >= 0) {
            throw new IllegalArgumentException("Y должен находиться строго между −5 и 3.");
        }
    }
}
