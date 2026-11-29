package ua.edu.nupp.kpp.server;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class ResponseTaskServlet extends HttpServlet {
    private final ResponseTaskService service = new ResponseTaskService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            writeJson(resp, 200, service.getAll());
        } catch (SQLException e) {
            log("Помилка бази даних", e);
            writeError(resp, 500, "Помилка бази даних");
        } catch (Exception e) {
            log("Непередбачена помилка сервера", e);
            writeError(resp, 500, "Внутрішня помилка сервера");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            String action = req.getParameter("action");
            if ("add".equals(action)) {
                service.add(readTask(req, null));
            } else if ("update".equals(action)) {
                service.update(readTask(req, parseLong(req, "id")));
            } else if ("delete".equals(action)) {
                service.delete(parseLong(req, "id"));
            } else {
                throw new IllegalArgumentException("Невідома дія: " + action);
            }
            writeJson(resp, 200, Map.of("status", "ok"));
        } catch (IllegalArgumentException e) {
            writeError(resp, 400, e.getMessage());
        } catch (SQLException e) {
            log("Помилка бази даних", e);
            writeError(resp, 500, "Помилка бази даних");
        } catch (Exception e) {
            log("Непередбачена помилка сервера", e);
            writeError(resp, 500, "Внутрішня помилка сервера");
        }
    }

    private ResponseTask readTask(HttpServletRequest req, Long id) {
        return new ResponseTask(id,
                parseLong(req, "incidentId"),
                req.getParameter("description"),
                req.getParameter("plannedDate"));
    }

    private static long parseLong(HttpServletRequest req, String name) {
        try {
            return Long.parseLong(req.getParameter(name).trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Некоректне значення параметра " + name);
        }
    }

    private void writeJson(HttpServletResponse resp, int status, Object data) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        mapper.writeValue(resp.getWriter(), data);
    }

    private void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        writeJson(resp, status, Map.of("error", String.valueOf(message)));
    }
}