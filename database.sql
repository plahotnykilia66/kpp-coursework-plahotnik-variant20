DROP DATABASE IF EXISTS transport_incident;
CREATE DATABASE transport_incident;
USE transport_incident;

-- МАРШРУТ
CREATE TABLE route(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_number VARCHAR(40) NOT NULL,
    start_point VARCHAR(160) NOT NULL,
    endpoint VARCHAR(160) NOT NULL,
    importance_factor DOUBLE NOT NULL
);

-- ТРАНСПОРТНИЙ ЗАСІБ
CREATE TABLE vehicle(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_id BIGINT NOT NULL,
    board_number VARCHAR(40) NOT NULL,
    license_number VARCHAR(40) NOT NULL,
    FOREIGN KEY (route_id) REFERENCES route(id)
);

-- ІНЦИДЕНТ
CREATE TABLE incident(

    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    state VARCHAR(30) NOT NULL,
    f1 DOUBLE NOT NULL,
    f2 DOUBLE NOT NULL,
    f3 DOUBLE NOT NULL,
    risk_index DOUBLE NOT NULL,
    FOREIGN KEY (vehicle_id) REFERENCES vehicle(id)
);


-- Завдання реагування
CREATE TABLE response_task(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    incident_id BIGINT NOT NULL,
    description VARCHAR(500) NOT NULL,
    planned_date VARCHAR(10),
    FOREIGN KEY (incident_id) REFERENCES incident(id)
);

-- ДОДАВАННЯ ПОЧАТКОВИХ ДАНИХ

-- МАРШРУТ
INSERT INTO route (route_number, start_point, endpoint, importance_factor) VALUES
('№12', 'Інститут звязку', 'Левада', 50.0),
('№2', 'Розсошинці', 'Північний', 60.0);

-- ТРАНСПОРТНИЙ ЗАСІБ
INSERT INTO vehicle (route_id, board_number, license_number) VALUES
(1, '129', 'BI4567AI'),
(2, '88', 'BI8899EE');


