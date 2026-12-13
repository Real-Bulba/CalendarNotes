package ru.notes;

import javafx.application.Application;
import java.util.Locale;

public class Main {
    private Main() {}

    /** Запускает календарь с русскими названиями дат. */
    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("ru-RU"));
        Application.launch(CalendarApp.class, args);
    }
}
