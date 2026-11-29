package ua.edu.nupp.kpp.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Logger;


public final class CsvVehicleReader {
    private static final Logger LOG = Logger.getLogger(CsvVehicleReader.class.getName());
    static final int COLUMNS = 4;

    /// Погоджений заголовок CSV (порядок і назви колонок фіксовані).
    public static final String HEADER = "id;route_id;board_number;license_number";

    /// Відносний шлях відносно каталогу client (звідки запускається mvn javafx:run).
    public static final Path DEFAULT_PATH = Path.of("sample-data", "vehicles.csv");

    private CsvVehicleReader() { }

    public static Vehicle readFirstVehicle(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) { // i = 0 — заголовок
            Vehicle v = parseLine(lines.get(i));
            if (v != null) {
                return v;
            }
        }
        throw new IOException("У файлі " + file + " немає коректних рядків даних");
    }

    public static Vehicle parseLine(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        String[] p = line.split(";", -1);
        if (p.length != COLUMNS) {
            LOG.warning("Пропущено рядок CSV (очікується " + COLUMNS + " поля): " + line);
            return null;
        }
        try {
            Long id = Long.parseLong(p[0].trim());
            long routeId = Long.parseLong(p[1].trim());
            return new Vehicle(id, routeId, p[2].trim(), p[3].trim());
        } catch (NumberFormatException e) {
            LOG.warning("Пропущено рядок CSV (некоректне число): " + line);
            return null;
        }
    }

    /**
     * Суворий розбір для фонового імпорту. Повертає null, якщо кількість полів не дорівнює 4
     * (рядок пропускається з WARNING). Некоректне число або порожній номер транспорту
     * спричиняє NumberFormatException / IllegalArgumentException — імпорт завершується помилкою.
     */
    public static Vehicle parseStrict(String line) {
        String[] p = line.split(";", -1);
        if (p.length != COLUMNS) {
            return null;
        }
        Long id = Long.parseLong(p[0].trim());
        long routeId = Long.parseLong(p[1].trim());
        String board = p[2].trim();
        String license = p[3].trim();
        if (board.isEmpty() || license.isEmpty()) {
            throw new IllegalArgumentException("порожній бортовий або державний номер");
        }
        return new Vehicle(id, routeId, board, license);
    }
}
