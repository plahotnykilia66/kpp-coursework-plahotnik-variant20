package ua.edu.nupp.kpp.server;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResponseTaskDAO {


    /// Додавання нового завдання реагування до бази даних
    public void add(ResponseTask rt) throws SQLException {
        String sql = "INSERT INTO response_task(incident_id,description,planned_date) VALUES(?,?,?)";
        try(Connection c=DBUtil.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            bind(p, rt);
            p.executeUpdate();
        }
    }

    /// Отримання списку завдань реагувань
    public List<ResponseTask> getAll() throws SQLException {
        List<ResponseTask> list = new ArrayList<>();
        try(Connection c=DBUtil.getConnection(); PreparedStatement p=c.prepareStatement("SELECT * FROM response_task ORDER BY id"); ResultSet r=p.executeQuery()) {
            while(r.next()) list.add(map(r));
        }
        return list;
    }

    /// Пошук конкретного завдання реагування
    public ResponseTask getById(long id) throws SQLException {
        try(Connection c=DBUtil.getConnection();
            PreparedStatement p=c.prepareStatement("SELECT * FROM response_task WHERE id=?")) {
            p.setLong(1, id);
            try(ResultSet r=p.executeQuery()) {
                return r.next()?map(r):null;

            }
        }
    }

    /// Апдейт завдання реагування
    public void update(ResponseTask rt) throws SQLException {
        String sql="UPDATE response_task SET incident_id=?,description=?,planned_date=? WHERE id=?";
        try(Connection c=DBUtil.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            bind(p, rt);
            p.setLong(4, rt.getId());
            p.executeUpdate();
        }
    }

    ///Видалення завдання реагування
    public void delete(long id) throws SQLException {
        try(Connection c=DBUtil.getConnection(); PreparedStatement p=c.prepareStatement("DELETE FROM response_task WHERE id=?")) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    private void bind(PreparedStatement p, ResponseTask rt) throws SQLException {
        p.setLong(1,rt.getIncidentId());
        p.setString(2,rt.getDescription());
        p.setString(3,rt.getPlannedDate());
    }

    private ResponseTask map(ResultSet r) throws SQLException {
        return new ResponseTask(r.getLong("id"),r.getLong("incident_id"),r.getString("description"),r.getString("planned_date"));
    }
}
