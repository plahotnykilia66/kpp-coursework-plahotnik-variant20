package ua.edu.nupp.kpp.client;

import javafx.concurrent.Task;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ImportVehicleTask extends Task<Integer> {

    private static final Logger LOG = Logger.getLogger(ImportVehicleTask.class.getName());

    private final Path file;
    private final HttpIncidentClient api;

    public ImportVehicleTask(Path file, HttpIncidentClient api) {
        this.file = file;
        this.api = api;
    }

    @Override
    protected Integer call() throws Exception {
        LOG.info("Початок імпорту CSV: " + file.getFileName());
        updateMessage("Читання файлу...");

        if (!Files.isReadable(file)) {
            throw new IOException("Файл не знайдено або він недоступний: " + file);
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            throw new IOException("Файл порожній: " + file);
        }
        // Заголовок перевіряється ДО першого POST, щоб у БД не потрапили зміщені значення.
        String header = lines.get(0).replace("﻿", "").trim();
        if (!CsvVehicleReader.HEADER.equals(header)) {
            throw new IllegalArgumentException("Неправильний заголовок CSV. Очікується: " + CsvVehicleReader.HEADER);
        }

        int total = 0;
        for (int i = 1; i < lines.size(); i++) {
            if (!lines.get(i).isBlank()) {
                total++;
            }
        }
        if (total == 0) {
            updateProgress(0, 1);
            updateMessage("Немає рядків для імпорту");
            LOG.info("Імпорт CSV: у файлі немає рядків даних");
            return 0;
        }

        int processed = 0; /// опрацьовані рядки (включно з пропущеними)
        int imported = 0;  /// лише рядки, які сервер підтвердив
        for (int i = 1; i < lines.size(); i++) {
            if (isCancelled()) {
                LOG.info("Імпорт CSV скасовано користувачем");
                break;
            }
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            int lineNo = i + 1; /// фізичний номер рядка у файлі (заголовок — 1)
            processed++;

            Vehicle v;
            try {
                v = CsvVehicleReader.parseStrict(line);
            } catch (IllegalArgumentException e) { // включно з NumberFormatException
                LOG.warning("Рядок " + lineNo + ": некоректне значення (" + e.getMessage() + ")");
                throw new IllegalArgumentException("Рядок " + lineNo + ": некоректне значення (" + e.getMessage() + ")", e);
            }
            if (v == null) {
                LOG.warning("Пропущено рядок " + lineNo + ": очікується " + CsvVehicleReader.COLUMNS + " поля");
            } else {
                try {
                    api.addVehicle(v);
                    imported++;
                } catch (RuntimeException e) {
                    LOG.log(Level.WARNING, "Рядок " + lineNo + ": сервер не прийняв запис", e);
                    throw new RuntimeException("Рядок " + lineNo + ": " + e.getMessage(), e);
                }
            }
            updateProgress(processed, total);
            updateMessage("Опрацьовано " + processed + " із " + total + ", імпортовано: " + imported);
        }
        LOG.info("Імпорт CSV завершено. Опрацьовано: " + processed + ", імпортовано: " + imported);
        return imported;
    }

}
