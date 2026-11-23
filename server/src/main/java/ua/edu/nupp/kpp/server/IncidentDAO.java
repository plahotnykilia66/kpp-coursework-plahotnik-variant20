package ua.edu.nupp.kpp.server;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IncidentDAO {


    ///Додавання нового інциденту
    public void add(Incident i) throws SQLException {
        String sql = "INSERT INTO incident(vehicle_id,state,f1,f2,f3,risk_index) VALUES(?,?,?,?,?,?)";
        try (Connection c=DBUtil.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            bind(p,i); p.executeUpdate();
        }
    }

    ///Отримання списку всіх інцидентів
    public List<Incident> getAll() throws SQLException {
        List<Incident> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT * FROM incident ORDER BY id");
             ResultSet r=p.executeQuery()) {
            while (r.next()) list.add(map(r));
        }
        return list;

    }

    ///Пошук інциденту
    public Incident getById(long id) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement("SELECT * FROM incident WHERE id=?")) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    /// Апдейт табличкий ігнциденту
    public void update(Incident inc) throws SQLException {
        String sql = "UPDATE incident SET vehicle_id=?, state=?, f1=?, f2=?, f3=?, risk_index=? WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, inc);
            p.setLong(7, inc.getId());
            p.executeUpdate();
        }
    }

    ///Апдейт інциденту
    public void updateState(long id, IncidentState state) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement p = c.prepareStatement("UPDATE incident SET state=? WHERE id=?")) {
            p.setString(1, state.name());
            p.setLong(2, id);
            p.executeUpdate();
        }
    }

    //Видалення інциденту
    public void delete(long id) throws SQLException {
        try(Connection c=DBUtil.getConnection();
            PreparedStatement p = c.prepareStatement("DELETE FROM incident WHERE id=?")) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    /// Допоміжний метод для прив'язки полів об'єкта до параметрів SQL-запиту
    private void bind(PreparedStatement p, Incident i) throws SQLException {
        p.setLong(1, i.getVehicleId());
        p.setString(2, i.getState().name());
        p.setDouble(3, i.getF1());
        p.setDouble(4, i.getF2());
        p.setDouble(5, i.getF3());
        p.setDouble(6, i.getRiskIndex());
    }

    /// Допоміжний метод для створення та заповнення об'єкта Vehicle з результатів бази даних
    private Incident map(ResultSet r) throws SQLException {
        return new Incident(
                r.getLong("id"),
                r.getLong("vehicle_id"),
                IncidentState.valueOf(r.getString("state")),
                r.getDouble("f1"),
                r.getDouble("f2"),
                r.getDouble("f3"),
                r.getDouble("risk_index")
        );
    }
}



