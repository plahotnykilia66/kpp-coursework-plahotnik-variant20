package ua.edu.nupp.kpp.client;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.logging.Level;
import java.util.logging.Logger;


public class MainApp extends Application {
    private static final Logger LOG = Logger.getLogger(MainApp.class.getName());

    private final HttpIncidentClient api = new HttpIncidentClient();

    /// --- Маршрут ---
    private final TableView<Route> routeTable = new TableView<>();
    private final TextField routeNumber = new TextField();
    private final TextField routeStart = new TextField();
    private final TextField routeEnd = new TextField();
    private final TextField routeImportance = new TextField();

    /// --- Транспортний засіб ---
    private final TableView<Vehicle> vehicleTable = new TableView<>();
    private final TextField vehicleRouteId = new TextField();
    private final TextField vehicleBoard = new TextField();
    private final TextField vehicleLicense = new TextField();
    private final Button importButton = new Button("Імпортувати CSV");
    private final ProgressBar importProgress = new ProgressBar(0);
    private final Label importStatus = new Label("CSV не імпортовано");

    /// --- Інцидент ---
    private final TableView<Incident> incidentTable = new TableView<>();
    private final TextField incidentVehicleId = new TextField();
    private final TextField incidentF1 = new TextField();
    private final TextField incidentDelay = new TextField();
    private final ComboBox<IncidentState> stateBox =
            new ComboBox<>(FXCollections.observableArrayList(IncidentState.values()));

    /// --- Завдання реагування ---
    private final TableView<ResponseTask> taskTable = new TableView<>();
    private final TextField taskIncidentId = new TextField();
    private final TextField taskDescription = new TextField();
    private final TextField taskPlannedDate = new TextField();

    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane(
                tab("Маршрут", routeTab()),
                tab("Транспортний засіб", vehicleTab()),
                tab("Інцидент", incidentTab()),
                tab("Завдання реагування", taskTab()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        stage.setTitle("Реєстрація інцидентів громадського транспорту");
        stage.setScene(new Scene(tabs, 1000, 600));
        stage.show();
        safe(this::refreshAll);
    }

    private Tab tab(String title, javafx.scene.Node content) {
        return new Tab(title, content);
    }

    /// ================= Маршрут =================

    private VBox routeTab() {
        routeTable.getColumns().addAll(
                col("ID", "id"), col("Номер маршруту", "routeNumber"), col("Початок", "startPoint"),
                col("Кінець", "endpoint"), col("Важливість (F2)", "importanceFactor"));
        routeTable.getSelectionModel().selectedItemProperty().addListener((o, a, r) -> {
            if (r != null) {
                routeNumber.setText(r.getRouteNumber());
                routeStart.setText(r.getStartPoint());
                routeEnd.setText(r.getEndpoint());
                routeImportance.setText(String.valueOf(r.getImportanceFactor()));
            }
        });
        Button add = new Button("Додати");
        add.setOnAction(e -> safe(() -> {
            api.addRoute(readRoute(null));
            refreshRoutes();
        }));
        Button upd = new Button("Змінити");
        upd.setOnAction(e -> safe(() -> {
            api.updateRoute(readRoute(selected(routeTable).getId()));
            refreshRoutes();
        }));
        Button del = new Button("Видалити");
        del.setOnAction(e -> safe(() -> {
            api.deleteRoute(selected(routeTable).getId());
            refreshAll();
        }));
        Button ref = new Button("Оновити");
        ref.setOnAction(e -> safe(this::refreshRoutes));
        return page(routeTable,
                form("Номер", routeNumber, "Початок", routeStart, "Кінець", routeEnd, "Важливість 0-100", routeImportance),
                new HBox(8, add, upd, del, ref));
    }

    private Route readRoute(Long id) {
        Route r = new Route();
        r.setId(id);
        r.setRouteNumber(routeNumber.getText().trim());
        r.setStartPoint(routeStart.getText().trim());
        r.setEndpoint(routeEnd.getText().trim());
        r.setImportanceFactor(number(routeImportance, "Важливість маршруту"));
        return r;
    }

    /// ================= Транспортний засіб =================

    private VBox vehicleTab() {
        vehicleTable.getColumns().addAll(
                col("ID", "id"), col("ID маршруту", "routeId"),
                col("Державний номер", "licenseNumber"), col("Бортовий номер", "boardNumber"));
        vehicleTable.getSelectionModel().selectedItemProperty().addListener((o, a, v) -> {
            if (v != null) {
                vehicleRouteId.setText(String.valueOf(v.getRouteId()));
                vehicleBoard.setText(v.getBoardNumber());
                vehicleLicense.setText(v.getLicenseNumber());
            }
        });
        Button add = new Button("Додати");
        add.setOnAction(e -> safe(() -> {
            api.addVehicle(readVehicle(null));
            refreshVehicles();
        }));
        Button upd = new Button("Змінити");
        upd.setOnAction(e -> safe(() -> {
            api.updateVehicle(readVehicle(selected(vehicleTable).getId()));
            refreshVehicles();
        }));
        Button del = new Button("Видалити");
        del.setOnAction(e -> safe(() -> {
            api.deleteVehicle(selected(vehicleTable).getId());
            refreshAll();
        }));
        Button ref = new Button("Оновити");
        ref.setOnAction(e -> safe(this::refreshVehicles));

        importButton.setOnAction(e -> startImport());

        return page(vehicleTable,
                form("ID маршруту", vehicleRouteId, "Бортовий номер", vehicleBoard, "Державний номер", vehicleLicense),
                new HBox(8, add, upd, del, ref),
                new HBox(8, importButton, importProgress, importStatus));
    }

    private Vehicle readVehicle(Long id) {
        Vehicle v = new Vehicle();
        v.setId(id);
        v.setRouteId(longValue(vehicleRouteId, "ID маршруту"));
        v.setBoardNumber(vehicleBoard.getText().trim());
        v.setLicenseNumber(vehicleLicense.getText().trim());
        return v;
    }

    private void startImport() {
        ImportVehicleTask task = new ImportVehicleTask(CsvVehicleReader.DEFAULT_PATH, api);

        importButton.setDisable(true);
        importProgress.progressProperty().bind(task.progressProperty());
        importStatus.textProperty().bind(task.messageProperty());

        task.setOnSucceeded(e -> {
            unbindImport();
            importStatus.setText("Готово. Імпортовано: " + task.getValue());
            safe(this::refreshVehicles); // дані беремо із сервера, а не додаємо локально
        });
        task.setOnFailed(e -> {
            unbindImport();
            Throwable ex = task.getException();
            LOG.log(Level.WARNING, "Імпорт CSV завершився помилкою", ex);
            importStatus.setText("Помилка імпорту. Частина записів могла бути збережена.");
            showError(ex);
            safe(this::refreshVehicles);
        });
        task.setOnCancelled(e -> {
            unbindImport();
            importStatus.setText("Імпорт скасовано; частина записів могла бути збережена.");
        });

        Thread thread = new Thread(task, "csv-import");
        thread.setDaemon(true);
        thread.start();
    }

    private void unbindImport() {
        importProgress.progressProperty().unbind();
        importStatus.textProperty().unbind();
        importButton.setDisable(false);
    }

    /// ================= Інцидент =================

    private VBox incidentTab() {
        incidentTable.getColumns().addAll(
                col("ID", "id"), col("ID транспорту", "vehicleId"), col("Стан", "state"),
                col("F1", "f1"), col("F2", "f2"), col("F3", "f3"), col("Показник I", "riskIndex"));
        incidentTable.getSelectionModel().selectedItemProperty().addListener((o, a, i) -> {
            if (i != null) {
                incidentVehicleId.setText(String.valueOf(i.getVehicleId()));
                incidentF1.setText(String.valueOf(i.getF1()));
                // F3 = delay/60*100, тому для редагування відновлюємо затримку у хвилинах
                incidentDelay.setText(String.valueOf(Math.round(i.getF3() * 60.0 / 100.0)));
                stateBox.setValue(i.getState());
            }
        });
        Button add = new Button("Додати");
        add.setOnAction(e -> safe(() -> {
            api.addIncident(longValue(incidentVehicleId, "ID транспорту"),
                    number(incidentF1, "F1"), number(incidentDelay, "Затримка"));
            refreshIncidents();
        }));
        Button upd = new Button("Змінити");
        upd.setOnAction(e -> safe(() -> {
            api.updateIncident(selected(incidentTable).getId(), longValue(incidentVehicleId, "ID транспорту"),
                    number(incidentF1, "F1"), number(incidentDelay, "Затримка"));
            refreshIncidents();
        }));
        Button del = new Button("Видалити");
        del.setOnAction(e -> safe(() -> {
            api.deleteIncident(selected(incidentTable).getId());
            refreshAll();
        }));
        Button ref = new Button("Оновити");
        ref.setOnAction(e -> safe(this::refreshIncidents));

        Button transition = new Button("Змінити стан");
        transition.setOnAction(e -> safe(() -> {
            Incident i = selected(incidentTable);
            if (stateBox.getValue() == null) {
                throw new IllegalArgumentException("Виберіть стан");
            }
            api.changeIncidentState(i.getId(), stateBox.getValue());
            refreshIncidents();
        }));
        return page(incidentTable,
                form("ID транспорту", incidentVehicleId, "F1 (вплив, 0-100)", incidentF1,
                        "Затримка, хв (F3 рахує сервер)", incidentDelay),
                new HBox(8, add, upd, del, ref),
                new HBox(8, new Label("Стан:"), stateBox, transition));
    }

    /// ================= Завдання реагування =================

    private VBox taskTab() {
        taskTable.getColumns().addAll(
                col("ID", "id"), col("ID інциденту", "incidentId"),
                col("Опис", "description"), col("Запланована дата", "plannedDate"));
        taskTable.getSelectionModel().selectedItemProperty().addListener((o, a, t) -> {
            if (t != null) {
                taskIncidentId.setText(String.valueOf(t.getIncidentId()));
                taskDescription.setText(t.getDescription());
                taskPlannedDate.setText(t.getPlannedDate());
            }
        });
        Button add = new Button("Додати");
        add.setOnAction(e -> safe(() -> {
            api.addTask(readTask(null));
            refreshTasks();
        }));
        Button upd = new Button("Змінити");
        upd.setOnAction(e -> safe(() -> {
            api.updateTask(readTask(selected(taskTable).getId()));
            refreshTasks();
        }));
        Button del = new Button("Видалити");
        del.setOnAction(e -> safe(() -> {
            api.deleteTask(selected(taskTable).getId());
            refreshTasks();
        }));
        Button ref = new Button("Оновити");
        ref.setOnAction(e -> safe(this::refreshTasks));
        return page(taskTable,
                form("ID інциденту", taskIncidentId, "Опис", taskDescription, "Дата YYYY-MM-DD", taskPlannedDate),
                new HBox(8, add, upd, del, ref));
    }

    private ResponseTask readTask(Long id) {
        ResponseTask t = new ResponseTask();
        t.setId(id);
        t.setIncidentId(longValue(taskIncidentId, "ID інциденту"));
        t.setDescription(taskDescription.getText().trim());
        t.setPlannedDate(taskPlannedDate.getText().trim()); // plannedDate залишається String
        return t;
    }

    // ================= refresh: дані завжди беруться із сервера =================

    private void refreshRoutes() {
        routeTable.setItems(FXCollections.observableArrayList(api.getRoutes()));
    }

    private void refreshVehicles() {
        vehicleTable.setItems(FXCollections.observableArrayList(api.getVehicles()));
    }

    private void refreshIncidents() {
        incidentTable.setItems(FXCollections.observableArrayList(api.getIncidents()));
    }

    private void refreshTasks() {
        taskTable.setItems(FXCollections.observableArrayList(api.getTasks()));
    }

    private void refreshAll() {
        refreshRoutes();
        refreshVehicles();
        refreshIncidents();
        refreshTasks();
    }

    // ================= допоміжні методи =================

    private void safe(ThrowingAction action) {
        try {
            action.run();
        } catch (Exception e) {
            LOG.warning(String.valueOf(e.getMessage()));
            showError(e);
        }
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }

    private void showError(Throwable e) {
        Alert a = new Alert(Alert.AlertType.ERROR, e == null ? "Помилка" : String.valueOf(e.getMessage()));
        a.setHeaderText("Помилка");
        a.showAndWait();
    }

    private <T> T selected(TableView<T> table) {
        T item = table.getSelectionModel().getSelectedItem();
        if (item == null) {
            throw new IllegalArgumentException("Виберіть запис");
        }
        return item;
    }

    private static double number(TextField f, String name) {
        try {
            return Double.parseDouble(f.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле «" + name + "» має містити число");
        }
    }

    private static long longValue(TextField f, String name) {
        try {
            return Long.parseLong(f.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле «" + name + "» має містити ціле число");
        }
    }

    private static <S> TableColumn<S, Object> col(String title, String property) {
        TableColumn<S, Object> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(property));
        c.setPrefWidth(150);
        return c;
    }

    private static HBox form(Object... labelAndField) {
        HBox box = new HBox(8);
        for (int i = 0; i < labelAndField.length; i += 2) {
            TextField field = (TextField) labelAndField[i + 1];
            box.getChildren().add(new VBox(2, new Label((String) labelAndField[i]), field));
        }
        return box;
    }

    private static VBox page(javafx.scene.Node... nodes) {
        VBox box = new VBox(10, nodes);
        box.setPadding(new Insets(10));
        VBox.setVgrow(nodes[0], javafx.scene.layout.Priority.ALWAYS);
        return box;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
