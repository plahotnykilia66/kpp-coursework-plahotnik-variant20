package ua.edu.nupp.kpp.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class HttpIncidentClient {
    private static final Logger LOG = Logger.getLogger(HttpIncidentClient.class.getName());

    public static final String DEFAULT_BASE = "http://localhost:8080/transport-incident-server";

    private final String base;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public HttpIncidentClient() {
        this(DEFAULT_BASE);
    }

    public HttpIncidentClient(String base) {
        this.base = base;
    }


    /// --- Читання (get) ---
    public List<Route> getRoutes() {
        return Arrays.asList(read(get("/routes"), Route[].class));
    }

    public List<Vehicle> getVehicles() {
        return Arrays.asList(read(get("/vehicles"), Vehicle[].class));
    }

    public List<Incident> getIncidents() {
        return Arrays.asList(read(get("/incidents"), Incident[].class));
    }

    public List<ResponseTask> getTasks() {
        return Arrays.asList(read(get("/tasks"), ResponseTask[].class));
    }


    /// --- Route ---
    public void addRoute(Route r) {
        post("/routes", routeParams("add", r));
    }

    public void updateRoute(Route r) {
        Map<String, String> p = routeParams("update", r);
        p.put("id", String.valueOf(r.getId()));
        post("/routes", p);
    }

    public void deleteRoute(long id) {
        post("/routes", idParams("delete", id));
    }

    private Map<String, String> routeParams(String action, Route r) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("routeNumber", r.getRouteNumber());
        p.put("startPoint", r.getStartPoint());
        p.put("endpoint", r.getEndpoint());
        p.put("importanceFactor", String.valueOf(r.getImportanceFactor()));
        return p;
    }


    /// Vehicle


    public void addVehicle(Vehicle v) {
        post("/vehicles", vehicleParams("add", v));
    }

    public void updateVehicle(Vehicle v) {
        Map<String, String> p = vehicleParams("update", v);
        p.put("id", String.valueOf(v.getId()));
        post("/vehicles", p);
    }

    public void deleteVehicle(long id) {
        post("/vehicles", idParams("delete", id));
    }

    private Map<String, String> vehicleParams(String action, Vehicle v) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("routeId", String.valueOf(v.getRouteId()));
        p.put("boardNumber", v.getBoardNumber());
        p.put("licenseNumber", v.getLicenseNumber());
        return p;
    }

    /// --- Incident ---

    public void addIncident(long vehicleId, double f1, double delayMin) {
        post("/incidents", incidentParams("add", vehicleId, f1, delayMin));
    }

    public void updateIncident(long id, long vehicleId, double f1, double delayMin) {
        Map<String, String> p = incidentParams("update", vehicleId, f1, delayMin);
        p.put("id", String.valueOf(id));
        post("/incidents", p);
    }

    public void deleteIncident(long id) {
        post("/incidents", idParams("delete", id));
    }
    public void changeIncidentState(long id, IncidentState state) {
        Map<String, String> p = idParams("transition", id);
        p.put("state", state.name());
        post("/incidents", p);
    }

    private Map<String, String> incidentParams(String action, long vehicleId, double f1, double delayMin) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("vehicleId", String.valueOf(vehicleId));
        p.put("f1", String.valueOf(f1));
        p.put("f3", String.valueOf(delayMin));
        return p;
    }

    /// --- ResponseTask ---
    public void addTask(ResponseTask t) {
        post("/tasks", taskParams("add", t));
    }

    public void updateTask(ResponseTask t) {
        Map<String, String> p = taskParams("update", t);
        p.put("id", String.valueOf(t.getId()));
        post("/tasks", p);
    }

    public void deleteTask(long id) {
        post("/tasks", idParams("delete", id));
    }

    private Map<String, String> taskParams(String action, ResponseTask t) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("incidentId", String.valueOf(t.getIncidentId()));
        p.put("description", t.getDescription());
        p.put("plannedDate", t.getPlannedDate());
        return p;
    }


    private Map<String, String> idParams(String action, long id) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("id", String.valueOf(id));
        return p;
    }

    private HttpRequest get(String path) {
        return HttpRequest.newBuilder(URI.create(base + path))
                .timeout(Duration.ofSeconds(15)).GET().build();
    }

    /** POST application/x-www-form-urlencoded; усі значення кодуються (кирилиця, пробіли, +, &). */
    private String post(String path, Map<String, String> params) {
        String body = params.entrySet().stream()
                .map(e -> enc(e.getKey()) + "=" + enc(e.getValue() == null ? "" : e.getValue()))
                .collect(Collectors.joining("&"));
        HttpRequest req = HttpRequest.newBuilder(URI.create(base + path))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        return send(req);
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    /// Відправляє запит; для статусу >= 400 формує виняток з текстом поля error із JSON-відповіді.
    private String send(HttpRequest req) {
        try {
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() >= 400) {
                String msg = extractError(resp.body());
                LOG.warning(req.method() + " " + req.uri() + " -> " + resp.statusCode() + ": " + msg);
                throw new RuntimeException(msg);
            }
            return resp.body();
        } catch (IOException e) {
            LOG.warning("Сервер недоступний: " + e.getMessage());
            throw new RuntimeException("Не вдалося з’єднатися із сервером (" + base + "). Перевірте, чи запущено Tomcat.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Запит перервано", e);
        }
    }

    private String extractError(String body) {
        try {
            JsonNode n = mapper.readTree(body);
            if (n != null && n.hasNonNull("error")) {
                return n.get("error").asText();
            }
        } catch (IOException ignored) {
            /// тіло не є JSON — повертаємо як є
        }
        return body == null || body.isBlank() ? "Помилка сервера" : body;
    }

    private <T> T read(HttpRequest req, Class<T> type) {
        String json = send(req);
        try {
            return mapper.readValue(json, type);
        } catch (IOException e) {
            LOG.warning("Некоректний JSON від сервера: " + e.getMessage());
            throw new RuntimeException("Некоректна відповідь сервера (JSON)", e);
        }
    }

}
