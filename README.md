# Реєстрація інцидентів громадського транспорту (КПП, варіант №20)

Клієнт–серверна система: JavaFX-клієнт працює із Servlet-сервером (Tomcat) через HTTP/JSON, сервер — з MySQL через DAO/JDBC. Клієнт не має прямого доступу до БД. Система реєструє інциденти на маршрутах, обчислює інтегральний показник ризику I = 0,40·F1 + 0,35·F2 + 0,25·F3 і контролює життєвий цикл REPORTED → CONFIRMED → RESPONDING → CLOSED. Транспортні засоби можна імпортувати з CSV у фоновому режимі (JavaFX Task).

## Технології
Java 21, Maven, JavaFX 21.0.2, Servlet API 4.0.1, Apache Tomcat 9.x, MySQL + Connector/J 9.7.0, Jackson 2.18.2, JUnit 5.11.4, Git.

## Структура
```
server/   Maven WAR: servlet, service, dao, model, тести (src/test)
client/   Maven JavaFX: MainApp, HttpIncidentClient, ImportVehicleTask, sample-data/vehicles.csv
database.sql
```

## Підготовка БД
1. Запустіть MySQL і виконайте `database.sql` (створює базу `transport_incident` і таблиці route, vehicle, incident, response_task).
2. Локальні URL, користувач і пароль задаються в `DBUtil`. Реальні паролі в репозиторій не додавайте.

## Запуск сервера
```
cd server
mvn clean package
```
Скопіюйте `server/target/transport-incident-server.war` до `webapps` Tomcat 9.x і запустіть Tomcat. Перевірка: http://localhost:8080/transport-incident-server/routes

## Запуск клієнта
```
cd client
mvn javafx:run
```
Tomcat і MySQL мають бути запущені. Клієнт запускайте з каталогу `client` (відносний шлях до CSV).

## Тести
```
cd server
mvn clean test
```
10 тестів JUnit 5: розрахунок F3 та I (4), переходи станів (4), валідація маршруту й інциденту (2). MySQL і Tomcat для них не потрібні.

## CSV-імпорт
Кнопка «Імпортувати CSV» на вкладці «Транспортний засіб» читає `client/sample-data/vehicles.csv` (UTF-8, роздільник `;`, 4 поля, перший рядок — заголовок):
```
id;route_id;board_number;license_number
3;1;101;BI1234AA
4;1;201;BI5678CH
```
Рядок з неправильною кількістю полів пропускається (WARNING у Logger); нечислове значення, помилка сервера або недоступний Tomcat завершують імпорт станом FAILED з повідомленням.

## Безпека репозиторію
У репозиторії не повинно бути `target/`, `.idea/`, `*.war`, `.env`, паролів і особистих даних.
