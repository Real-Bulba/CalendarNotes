package ru.notes;

import java.time.LocalDate;

/**
 * Заметка без привязки к позиции в списке.
 * @param id постоянный номер в файле
 * @param date день, выбранный пользователем
 * @param text содержание заметки
 */
public record Note(long id, LocalDate date, String text) {
    /**
     * Проверяет данные, поступившие из формы или из файла.
     * @param id положительный идентификатор
     * @param date дата заметки
     * @param text текст длиной до 250 символов
     * @throws IllegalArgumentException при недопустимых данных
     */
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

    /**
     * Формирует строку с разделителями табуляции.
     * @return запись для файла
     */
    public String toLine() {
        return id + "\t" + date + "\t" + text;
    }

    /**
     * Восстанавливает заметку из трёх полей.
     * @param line строка файла
     * @return прочитанная заметка
     */
    public static Note parse(String line) {
        String[] parts = line.split("\t", 3);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Неверная строка файла.");
        }
        return new Note(Long.parseLong(parts[0]), LocalDate.parse(parts[1]), parts[2]);
    }
}
