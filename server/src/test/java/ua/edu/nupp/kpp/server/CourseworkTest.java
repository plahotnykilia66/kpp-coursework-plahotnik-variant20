package ua.edu.nupp.kpp.server;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CourseworkTest {
    /// ---------- F3 та інтегральний показник ----------

    @Test
    void f3WithoutDelayIsZero() {
        assertEquals(0.0, RiskCalculator.factor3(0), 0.001);
    }

    @Test
    void f3ForDelay30Is50() {
        assertEquals(50.0, RiskCalculator.factor3(30), 0.001);
    }

    @Test
    void f3CappedAt100() {
        assertEquals(100.0, RiskCalculator.factor3(90), 0.001);
    }

    @Test
    void riskForSampleDataIs63() {
        // I = 0,40*80 + 0,35*60 + 0,25*40 = 32 + 21 + 10 = 63
        assertEquals(63.0, RiskCalculator.calculate(80, 60, 40), 0.001);
    }

    /// ---------- життєвий цикл ----------

    @Test
    void reportedToConfirmedAllowed() {
        assertTrue(IncidentService.isAllowedTransition(IncidentState.REPORTED, IncidentState.CONFIRMED));
    }

    @Test
    void confirmedToResponseAllowed() {
        assertTrue(IncidentService.isAllowedTransition(IncidentState.CONFIRMED, IncidentState.RESPONDING));
    }

    @Test
    void responseToClosedAllowed() {
        assertTrue(IncidentService.isAllowedTransition(IncidentState.RESPONDING, IncidentState.CLOSED));
    }

    @Test
    void reportedToClosedRejected() {
        assertFalse(IncidentService.isAllowedTransition(IncidentState.REPORTED, IncidentState.CLOSED));
    }

    /// ---------- валідація ----------

    @Test
    void routeValidationWorks() {
        Route route = new Route(null, "2", "Центр", "Вокзал", 120); // важливість поза межами 0..100
        assertThrows(IllegalArgumentException.class, () -> RouteService.validate(route));
    }

    @Test
    void incidentValidationWorks() {
        Incident incident = new Incident();
        incident.setVehicleId(1);
        incident.setState(IncidentState.REPORTED);
        incident.setF1(101); // F1 поза межами 0..100
        assertThrows(IllegalArgumentException.class, () -> IncidentService.validate(incident));
    }
}
