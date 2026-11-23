package ua.edu.nupp.kpp.server;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RouteDAO {

    ///Створення нового маршруту
    public void add(Route r) throws SQLException {
        String sql = "INSERT INTO route(route_number, start_point, endpoint, importance_factor) VALUES(?, ?, ?, ?)";
        try(Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, r.getRouteNumber());
            p.setString(2, r.getStartPoint());
            p.setString(3, r.getEndpoint());
            p.setDouble(4, r.getImportanceFactor());
            p.executeUpdate();
        }
    }

    ///Отримання списку всіх маршрутів
    public List <Route> getAll() throws SQLException {
        List<Route> list = new ArrayList<>();
        String sql = "SELECT id,route_number,start_point,endpoint,importance_factor FROM route ORDER BY id";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            while (r.next()) list.add(new Route(
                    r.getLong("id"),
                    r.getString("route_number"),
                    r.getString("start_point"),
                    r.getString("endpoint"),
                    r.getDouble("importance_factor")
            ));

        }
        return list;
    }

    /// Пошук маршруту
    public Route getById(long id) throws SQLException{
        String sql = "SELECT id,route_number,start_point,endpoint,importance_factor FROM route WHERE id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? new Route(
                        r.getLong("id"),
                        r.getString("route_number"),
                        r.getString("start_point"),
                        r.getString("endpoint"),
                        r.getDouble("importance_factor")
                ) : null;
            }
        }
    }

    /// Апдейт існуючого маршруту
    public void update(Route r) throws SQLException {
        String sql = "UPDATE route SET route_number=?,start_point=?,endpoint=?,importance_factor=? WHERE id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, r.getRouteNumber());
            p.setString(2, r.getStartPoint());
            p.setString(3, r.getEndpoint());
            p.setDouble(4, r.getImportanceFactor());
            p.setLong(5, r.getId());
            p.executeUpdate();
        }
    }

    ///Видалення маршруту
    public void delete(long id) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement("DELETE FROM route WHERE id=?")) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }
}
