package ru.notes;

import javafx.application.Application;
import java.util.Locale;

/** Точка входа при запуске исполняемого JAR. */
public class Main {
    /** Запуск выполняется статическим методом. */
    private Main() {}

    /**
     * Устанавливает русский язык календаря и открывает окно.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("ru-RU"));
        Application.launch(CalendarApp.class, args);
    }
}
