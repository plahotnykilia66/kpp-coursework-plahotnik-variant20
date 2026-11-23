package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class VehicleService {
    private static final Logger LOG =
            Logger.getLogger(VehicleService.class.getName());
    private final VehicleDAO dao = new VehicleDAO();
    private final RouteDAO routeDao = new RouteDAO();

    public List<Vehicle> getAll() throws SQLException {
        return dao.getAll();
    }

    public Vehicle getById(long id) throws SQLException{
        return dao.getById(id);
    }

    public void add(Vehicle v) throws SQLException {
        validate(v);
        requireRoute(v.getRouteId());
        dao.add(v);
        LOG.info("Додано транспортний засіб");
    }

    public void update(Vehicle v) throws SQLException {
        validate(v);
        requireRoute(v.getRouteId());
        dao.update(v);
        LOG.info("Оновлено транспортний засіб");
    }

    public void delete(long id) throws SQLException {
        dao.delete(id);
        LOG.info("Видалено транспортний засіб");
    }


    private void validate(Vehicle v) {
        if (v == null || blank(v.getBoardNumber()) || blank(v.getLicenseNumber())) {
            throw new IllegalArgumentException("Усі текстові поля транспортного засобу є обов'язковими");

        }
        if (v.getRouteId() <= 0) {
            throw new IllegalArgumentException("Необхідно вказати маршрут");
        }
    }

    private void requireRoute(long routeId) throws SQLException {
        if (routeDao.getById(routeId) == null) {
            throw new IllegalArgumentException("Маршрут не знайдено");
        }
    }

    private static boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
