package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class IncidentService {
    private static final Logger LOG =
            Logger.getLogger(IncidentService.class.getName());
    private final IncidentDAO dao=new IncidentDAO();
    private final VehicleDAO vehicleDAO=new VehicleDAO();
    private final RouteDAO routeDAO=new RouteDAO();

    public List<Incident> getAll() throws SQLException {
        return dao.getAll();
    }

    public Incident getById(long id) throws SQLException {
        return dao.getById(id);
    }

    public void add(Incident i) throws SQLException {
        validate(i);
        dao.add(fromVehicle(i, IncidentState.REPORTED));
        LOG.info("Створено інцидент");
    }

    public void update(Incident i) throws SQLException {
        validate(i);
        Incident old=dao.getById(i.getId());
        if(old==null) throw new
                IllegalArgumentException("Інцидент не знайдено");
        dao.update(fromVehicle(i, old.getState()));
        LOG.info("Оновлено інцидент");
    }


    public void delete(long id) throws SQLException {
        dao.delete(id);
        LOG.info("Видалено інцидент");
    }

    public void changeState(long id, IncidentState next) throws SQLException {
        Incident current = dao.getById(id);
        if (current == null) {
            throw new IllegalArgumentException("Інцидент не знайдено");
        }
        if (!isAllowedTransition(current.getState(), next)) {
            LOG.warning("Недопустимий перехід стану: "
                    + current.getState() + " -> " + next);
            throw new IllegalArgumentException("Недопустимий перехід стану");
        }
        dao.updateState(id, next);
        LOG.info("Змінено стан: " + current.getState() + " -> " + next);
    }

    public static boolean isAllowedTransition(IncidentState from, IncidentState to) {
        return (from == IncidentState.REPORTED && to == IncidentState.CONFIRMED)
                || (from == IncidentState.CONFIRMED && to == IncidentState.RESPONDING)
                || (from == IncidentState.RESPONDING && to == IncidentState.CLOSED);
    }

    static void validate(Incident i) {
        if(i==null || i.getVehicleId()<=0) throw new
                IllegalArgumentException("Некоректні основні дані інциденту");
        if(i.getF1()<0 || i.getF1()>100 || i.getF3()<0 ) throw new
                IllegalArgumentException("F1 має бути в діапазоні 0..100 а F3 не може бути відємним");
    }
    private Incident fromVehicle(Incident i, IncidentState state) throws SQLException {
        Vehicle v=vehicleDAO.getById(i.getVehicleId());
        if(v==null) throw new IllegalArgumentException("Транспортний засіб не знайдено");

        Route r=routeDAO.getById(v.getRouteId());
        if(r==null) throw new IllegalArgumentException("Маршрут не знайдено");

        double f1=i.getF1();
        double f2=r.getImportanceFactor(); /// F2 беремо з Route
        double f3 = RiskCalculator.factor3(i.getF3());

        return new Incident(i.getId(),i.getVehicleId(),state,f1,f2,f3,
                RiskCalculator.calculate(f1,f2,f3));
    }


}


