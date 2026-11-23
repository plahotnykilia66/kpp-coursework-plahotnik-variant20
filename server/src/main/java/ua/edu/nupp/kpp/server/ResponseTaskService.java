package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class ResponseTaskService {
    private static final Logger LOG =
            Logger.getLogger(ResponseTaskService.class.getName());

    private final ResponseTaskDAO dao = new ResponseTaskDAO();
    private final IncidentDAO incidentDAO = new IncidentDAO();

    public List<ResponseTask> getAll() throws SQLException {
        return dao.getAll();
    }

    public ResponseTask getById(long id) throws SQLException{
        return dao.getById(id);
    }

    public void add(ResponseTask t) throws SQLException {
        validate(t);
        requireIncident(t.getIncidentId());
        dao.add(t);
        LOG.info("Додано завдання реагування");
    }

    public void update(ResponseTask t) throws SQLException {
        validate(t);
        requireIncident(t.getIncidentId());
        dao.update(t);
        LOG.info("Оновлено завдання реагування");
    }

    public void delete(long id) throws SQLException {
        dao.delete(id);
        LOG.info("Видалено завдання реагування");
    }

    static void validate(ResponseTask t) {
        if (t == null || t.getIncidentId() <= 0 || t.getDescription() == null || t.getDescription().isBlank())
            throw new IllegalArgumentException("Некоректні дані завдання реагування");

    }

    private void requireIncident(long id) throws SQLException {
        if (incidentDAO.getById(id) == null) throw new IllegalArgumentException("Інцидент не знайдено");
    }



}

