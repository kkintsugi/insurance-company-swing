package controller;

import model.*;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/*
Формат файлу: один рядок на об'єкт, поля розділені символом ";".

AGENT;id;ПІБ;телефон
CLIENT;id;ПІБ;телефон
POLICY;id;ТИП;страховий випадок;вартість;id клієнта;id агента;дата початку;дата завершення

Дати записуються у форматі рррр-мм-дд.
*/
public class DataStorage {
    public static final String SEPARATOR = ";";

    // Перевірка тексту, який користувач вводить у поле. Символ ";" зламав би файл.
    public static void checkText(String fieldName, String value) {
        if (value != null && value.contains(SEPARATOR)) {
            throw new IllegalArgumentException(fieldName + " не може містити символ \"" + SEPARATOR + "\"");
        }
    }

    // Метод для створення типових даних, по три об'єкти кожного виду.
    // Агент 1 має двох клієнтів, агент 3 жодного, тип "Автоцивілка" зустрічається двічі.
    public static void fillDefaultData(InsuranceManager manager) {
        Agent a1 = manager.createAgent("Коваленко Ірина Петрівна", "0501112233");
        Agent a2 = manager.createAgent("Шевченко Андрій Олегович", "0672223344");
        manager.createAgent("Бондаренко Світлана Миколаївна", "0933334455");

        Client c1 = manager.createClient("Мельник Олег Іванович", "0504445566");
        Client c2 = manager.createClient("Антоненко Марія Василівна", "0675556677");
        Client c3 = manager.createClient("Петренко Віктор Сергійович", "0936667788");

        manager.createPolicy(InsuranceType.AUTO, "ДТП", 4500.0, c1, a1,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        manager.createPolicy(InsuranceType.AUTO, "Угон автомобіля", 6200.0, c2, a1,
                LocalDate.of(2026, 3, 15), LocalDate.of(2027, 3, 14));
        manager.createPolicy(InsuranceType.MEDICAL, "Госпіталізація", 3800.0, c3, a2,
                LocalDate.of(2025, 5, 1), LocalDate.of(2026, 4, 30));
    }

    // Метод для збереження даних у переданий файл з переданого InsuranceManager
    public static void save(Path file, InsuranceManager manager) throws IOException {
        Path tmpFile = Path.of(file.toString() + ".tmp");

        try {
            // Спочатку записуємо дані у тимчасовий файл
            try (BufferedWriter writer = Files.newBufferedWriter(tmpFile, StandardCharsets.UTF_8)) {
                for (Agent a : manager.getAgents()) {
                    writer.write("AGENT" + SEPARATOR + a.getId() + SEPARATOR + a.getFullName() + SEPARATOR + a.getPhoneNumber());
                    writer.newLine();
                }

                for (Client c : manager.getClients()) {
                    writer.write("CLIENT" + SEPARATOR + c.getId() + SEPARATOR + c.getFullName() + SEPARATOR + c.getPhoneNumber());
                    writer.newLine();
                }

                for (Policy p : manager.getPolicies()) {
                    writer.write("POLICY" + SEPARATOR + p.getId()
                            + SEPARATOR + p.getInsuranceType().name()
                            + SEPARATOR + p.getInsuredEvent()
                            + SEPARATOR + p.getCost()
                            + SEPARATOR + p.getClient().getId()
                            + SEPARATOR + p.getAgent().getId()
                            + SEPARATOR + p.getPeriod().getStartDate()
                            + SEPARATOR + p.getPeriod().getEndDate());
                    writer.newLine();
                }
            }

            // Якщо запис пройшов без помилок, то заміняємо старий файл новим
            Files.move(tmpFile, file, StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            throw new IOException("Помилка запису файлу " + file.getFileName(), e);
        } finally {
            // У будь-якому випадку видаляємо тимчасовий файл, якшо він і залишився
            Files.deleteIfExists(tmpFile);
        }
    }

    // Метод для завантаження даних з файлу в переданий InsuranceManager
    // Дані спочатку читаються у тимчасовий менеджер, і якщо у файлі є помилка,
    // виникає виняток, а поточні дані програми залишаються без змін.
    public static void load(Path file, InsuranceManager manager) throws IOException {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } // Тут відсутність файлу не обгортаємо, так як інтерфейс показує для нього окреме повідомлення
        catch (NoSuchFileException e) {
            throw e;
        } catch (IOException e) {
            throw new IOException("Помилка читання файлу " + file.getFileName(), e);
        }

        InsuranceManager tempManager = new InsuranceManager();

        // Перший прохід для агентів й клієнтів (так як поліси посилаються на них)
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(SEPARATOR);
            String kind = parts[0].strip(); // Отримуємо тип об'єкта
            try {
                if (kind.equals("AGENT")) {
                    checkFieldCount(parts, 4);
                    tempManager.addAgent(new Agent(parts[1].strip(), parts[2].strip(), parts[3].strip()));
                } else if (kind.equals("CLIENT")) {
                    checkFieldCount(parts, 4);
                    tempManager.addClient(new Client(parts[1].strip(), parts[2].strip(), parts[3].strip()));
                } else if (!kind.equals("POLICY")) {
                    throw new IllegalArgumentException("Невідомий тип запису \"" + kind + "\"");
                }
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(file.getFileName() + ", рядок " + (i + 1) + ": " + e.getMessage());
            }
        }

        // Прохід 2 для полісів, так як у нас вже є потрібні агенти і клієнти для створення полісів
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(SEPARATOR);
            if (!parts[0].strip().equals("POLICY")) { // Якщо об'єкт не класу Policy
                continue;
            }
            try {
                checkFieldCount(parts, 9);
                InsuranceType type = parseType(parts[2].strip());
                double cost = parseCost(parts[4].strip());
                Client client = tempManager.findClientById(parts[5].strip());
                if (client == null) {
                    throw new IllegalArgumentException("клієнта з ID \"" + parts[5].strip() + "\" не знайдено");
                }
                Agent agent = tempManager.findAgentById(parts[6].strip());
                if (agent == null) {
                    throw new IllegalArgumentException("агента з ID \"" + parts[6].strip() + "\" не знайдено");
                }
                LocalDate startDate = parseDate(parts[7].strip());
                LocalDate endDate = parseDate(parts[8].strip());
                tempManager.addPolicy(new Policy(parts[1].strip(), type, parts[3].strip(), cost,
                        client, agent, startDate, endDate));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(file.getFileName() + ", рядок " + (i + 1) + ": " + e.getMessage());
            }
        }
        manager.replaceDataWith(tempManager);
    }

    // Допоміжні методи для роботи з файлами
    private static void checkFieldCount(String[] parts, int expected) {
        if (parts.length != expected) {
            throw new IllegalArgumentException("очікується полів: " + expected + ", отримано: " + parts.length);
        }
    }

    private static InsuranceType parseType(String text) {
        try {
            return InsuranceType.valueOf(text);
        } catch (IllegalArgumentException _) {
            throw new IllegalArgumentException("невідомий тип страхування \"" + text + "\"");
        }
    }

    private static double parseCost(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException _) {
            throw new IllegalArgumentException("некоректна вартість \"" + text + "\"");
        }
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException _) {
            throw new IllegalArgumentException("некоректна дата \"" + text + "\" (потрібен формат рррр-мм-дд)");
        }
    }
}
