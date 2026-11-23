package ua.edu.nupp.kpp.server;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

///Додавання нового транспортного засобу
public class VehicleDAO {
    public void add(Vehicle v) throws SQLException {
        String sql = "INSERT INTO vehicle(route_id, board_number, license_number) VALUES(?,?,?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, v);
            p.executeUpdate();
        }
    }

    /// Отримання списку транспортних засобів
    public List<Vehicle> getAll() throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicle ORDER BY id";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql);
             ResultSet res = p.executeQuery()) {
            while (res.next()) {
                list.add(map(res));
            }
        }
        return list;
    }

    /// Пошук транспортного засобу
    public Vehicle getById(long id) throws SQLException {
        String sql = "SELECT * FROM vehicle WHERE id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    /// Апдейт існуючого транспорту
    public void update(Vehicle v) throws SQLException {
        String sql = "UPDATE vehicle SET route_id=?, board_number=?, license_number=? WHERE id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, v);
            p.setLong(4, v.getId());
            p.executeUpdate();
        }
    }

    /// Видалення транспортного засобу
    public void delete(long id) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement("DELETE FROM vehicle WHERE id=?")) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    /// Допоміжний метод для прив'язки полів об'єкта до параметрів SQL-запиту
    private void bind(PreparedStatement p, Vehicle v) throws SQLException {
        p.setLong(1, v.getRouteId());
        p.setString(2, v.getBoardNumber());
        p.setString(3, v.getLicenseNumber());
    }

    /// Допоміжний метод для створення та заповнення об'єкта Vehicle з результатів бази даних
    private Vehicle map(ResultSet r) throws SQLException {
        return new Vehicle(
                r.getLong("id"),
                r.getLong("route_id"),
                r.getString("board_number"),
                r.getString("license_number")
        );
    }


}
