package ua.edu.nupp.kpp.server;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class RouteService {
    private final RouteDAO dao = new RouteDAO();
    private static final Logger LOG =
            Logger.getLogger(RouteService.class.getName());

    public List<Route> getAll() throws SQLException {
        return dao.getAll();
    }

    public Route getById(long id) throws SQLException{
        return dao.getById(id);
    }

    public void add(Route r) throws SQLException {
        validate(r);
        dao.add(r);
        LOG.info("Додано новий маршрут");
    }

    public void update(Route r) throws SQLException {
        validate(r);
        dao.update(r);
        LOG.info("Оновлено маршрут");
    }


    public void delete(long id) throws SQLException {
        dao.delete(id);
        LOG.info("Маршрут видалено");
    }

    static void validate(Route r) {
        if (r == null || blank(r.getRouteNumber()) || blank(r.getStartPoint()) || blank(r.getEndpoint())) {
            throw new IllegalArgumentException("Усі текстові поля маршруту є обов'язковими");

        }
        /// ImportanceFactor це те саме f2 тому робимо щоь воно не було більше 100 і не менше 0
        double f2 = r.getImportanceFactor();
        if (Double.isNaN(f2) || f2 < 0 || f2 > 100) {
            throw new IllegalArgumentException("F2 має бути в діапазоні 0..100");
        }
    }



    private static boolean blank(String v) {
        return v == null || v.isBlank();
    }
}