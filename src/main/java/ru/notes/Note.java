package ru.notes;

import java.time.LocalDate;

public record Note(long id, LocalDate date, String text) {
    /** Принимает только непустую строку длиной до 250 символов. */
    public Note {
        if (id <= 0 || date == null) {
            throw new IllegalArgumentException("Проверьте дату и ID.");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Введите текст заметки.");
        }
        text = text.strip();
        if (text.length() > 250 || text.contains("\n") || text.contains("\r")) {
            throw new IllegalArgumentException("Нужна одна строка до 250 символов.");
        }
    }

    /** Записывает ID, дату и текст через табуляцию. */
    public String toLine() {
        return id + "\t" + date + "\t" + text;
    }

    /** Делит строку по первым двум табуляциям, сохраняя остальные в тексте. */
    public static Note parse(String line) {
        String[] parts = line.split("\t", 3);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Неверная строка файла.");
        }
        return new Note(Long.parseLong(parts[0]), LocalDate.parse(parts[1]), parts[2]);
    }
}
