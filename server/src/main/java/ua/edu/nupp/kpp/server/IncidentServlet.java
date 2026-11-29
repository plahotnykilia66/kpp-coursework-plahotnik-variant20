package ua.edu.nupp.kpp.server;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class IncidentServlet extends HttpServlet {
    private final IncidentService service = new IncidentService();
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
                service.add(readIncident(req, null));
            } else if ("update".equals(action)) {
                service.update(readIncident(req, parseLong(req, "id")));
            } else if ("transition".equals(action)) {
                service.changeState(parseLong(req, "id"), parseState(req));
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

    // від користувача приходять лише vehicleId, f1 і затримка (f3, хв);
    // f2, riskIndex і стан визначає Service
    private Incident readIncident(HttpServletRequest req, Long id) {
        return new Incident(id,
                parseLong(req, "vehicleId"),
                IncidentState.REPORTED,
                parseDouble(req, "f1"),
                0,
                parseDouble(req, "f3"),
                0);
    }

    private static IncidentState parseState(HttpServletRequest req) {
        try {
            return IncidentState.valueOf(req.getParameter("state").trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Некоректне значення стану");
        }
    }

    private static long parseLong(HttpServletRequest req, String name) {
        try {
            return Long.parseLong(req.getParameter(name).trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Некоректне значення параметра " + name);
        }
    }

    private static double parseDouble(HttpServletRequest req, String name) {
        try {
            return Double.parseDouble(req.getParameter(name).trim().replace(',', '.'));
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