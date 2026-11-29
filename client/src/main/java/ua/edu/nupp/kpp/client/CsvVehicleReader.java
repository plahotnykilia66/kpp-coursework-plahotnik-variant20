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

    /** Відносний шлях відносно каталогу client (звідки запускається mvn javafx:run). */
    public static final Path DEFAULT_PATH = Path.of("sample-data", "vehicles.csv");

    private CsvVehicleReader() { }

    /** Читає файл, пропускає заголовок і повертає перший коректний рядок як клієнтську модель Vehicle. */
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

    /** Розбирає один рядок. Повертає null, якщо рядок порожній або має неправильну кількість полів. */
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

}
