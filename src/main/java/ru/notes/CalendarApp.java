package ru.notes;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Главное окно календаря и обработчики действий пользователя. */
public class CalendarApp extends Application {
    private static final Logger LOG = LogManager.getLogger(CalendarApp.class);
    private final HolidayService service = new HolidayService();
    private final DatePicker picker = new DatePicker(LocalDate.now());
    private final Label title = new Label();
    private final Label status = new Label();
    private final Label message = new Label();
    private final ListView<Note> list = new ListView<>();
    private final TextField input = new TextField();
    private NoteStore store;

    /** Создаёт элементы окна в потоке JavaFX. */
    public CalendarApp() {}

    /**
     * Открывает хранилище и показывает записи на сегодня.
     * @param stage главное окно приложения
     */
    @Override
    public void start(Stage stage) {
        VBox root = new VBox(14, header(), status, editor(), table(), actions(), message);
        root.getStyleClass().add("page");
        Scene scene = new Scene(root, 810, 535);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setTitle("Заметки и календарь");
        stage.setMinWidth(780);
        stage.setMinHeight(510);
        stage.setScene(scene);
        stage.show();
        openStore(root);
    }

    /**
     * При повреждении файла запрещает запись поверх старых данных.
     * @param root контейнер элементов окна
     */
    private void openStore(VBox root) {
        Path file = Path.of(System.getProperty("user.home"), "CalendarNotes", "notes.tsv");
        try {
            store = new NoteStore(file);
            showDay();
            input.requestFocus();
            LOG.info("Приложение запущено");
        } catch (IOException | SecurityException e) {
            LOG.error("Нельзя открыть файл {}", file, e);
            root.getChildren().setAll(new Label("Не удалось открыть заметки"),
                    new Label(file.toString()),
                    new Label("Проверьте файл и права доступа. Данные не перезаписаны."));
        }
    }

    /**
     * Связывает кнопки перехода с календарём.
     * @return строка с датой и навигацией
     */
    private HBox header() {
        title.getStyleClass().add("title");
        title.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(title, Priority.ALWAYS);
        picker.setEditable(false);
        picker.setPrefWidth(158);
        picker.setOnAction(e -> showDay());
        Button today = new Button("Сегодня");
        today.setOnAction(e -> picker.setValue(LocalDate.now()));
        Button back = new Button("‹");
        Button forward = new Button("›");
        back.setOnAction(e -> picker.setValue(picker.getValue().minusDays(1)));
        forward.setOnAction(e -> picker.setValue(picker.getValue().plusDays(1)));
        HBox row = new HBox(8, title, back, picker, forward, today);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * Настраивает добавление кнопкой и клавишей Enter.
     * @return поле текста и кнопка добавления
     */
    private HBox editor() {
        status.getStyleClass().add("status");
        status.setMaxWidth(Double.MAX_VALUE);
        input.setPromptText("Новая заметка на выбранный день");
        HBox.setHgrow(input, Priority.ALWAYS);
        Button add = new Button("Добавить");
        add.getStyleClass().add("primary");
        add.setOnAction(e -> addNote());
        input.setOnAction(e -> addNote());
        return new HBox(10, input, add);
    }

    /**
     * Задаёт заголовки и способ оформления строки списка.
     * @return список заметок с заголовками
     */
    private VBox table() {
        Label number = new Label("№");
        Label id = new Label("ID");
        number.setMinWidth(38);
        id.setMinWidth(76);
        HBox columns = new HBox(12, number, id, new Label("Заметка"));
        columns.getStyleClass().add("columns");
        list.setCellFactory(view -> new NoteCell());
        list.getSelectionModel().selectedItemProperty().addListener((p, old, note) -> {
            if (note != null) {
                feedback("Выбрана заметка с ID " + note.id(), false);
            }
        });
        list.setPlaceholder(new Label("На этот день заметок пока нет"));
        VBox box = new VBox(columns, list);
        VBox.setVgrow(list, Priority.ALWAYS);
        VBox.setVgrow(box, Priority.ALWAYS);
        return box;
    }

    /**
     * Разделяет удаление записи и очистку дня.
     * @return панель операций
     */
    private HBox actions() {
        Button delete = new Button("Удалить выбранную");
        Button clear = new Button("Очистить день");
        delete.setOnAction(e -> remove(false));
        clear.setOnAction(e -> remove(true));
        clear.getStyleClass().add("danger");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        return new HBox(delete, space, clear);
    }

    /** Показывает записи сразу, затем обновляет сведения о дне. */
    private void showDay() {
        LocalDate date = picker.getValue();
        if (date == null || date.getYear() < 1 || date.getYear() > 9999) {
            picker.setValue(LocalDate.now());
            return;
        }
        title.setText(date.format(DateTimeFormatter.ofPattern("d MMMM, EEEE")));
        status.setText("Проверка календаря РФ…");
        refresh();
        service.request(date).thenAccept(result -> Platform.runLater(() -> {
            if (date.equals(picker.getValue())) {
                status.setText(result);
            }
        }));
    }

    /** Сбрасывает выбор и заново нумерует список текущего дня. */
    private void refresh() {
        list.getSelectionModel().clearSelection();
        list.getItems().setAll(store.forDay(picker.getValue()));
        list.refresh();
        feedback("Заметок за день — " + list.getItems().size(), false);
    }

    /** Сохраняет текст. При отказе записи оставляет ввод для исправления. */
    private void addNote() {
        try {
            Note note = store.add(picker.getValue(), input.getText());
            LOG.info("Добавлена заметка ID {} за {}", note.id(), note.date());
            input.clear();
            refresh();
            list.scrollTo(note);
            input.requestFocus();
        } catch (IllegalArgumentException e) {
            feedback(e.getMessage(), true);
        } catch (IOException | SecurityException e) {
            writeError(e);
        }
    }

    /**
     * Проверяет выбор и выполняет подтверждённое удаление.
     * @param all true для очистки всего дня
     */
    private void remove(boolean all) {
        LocalDate date = picker.getValue();
        Note note = list.getSelectionModel().getSelectedItem();
        if (list.getItems().isEmpty()) {
            feedback("За этот день нет записей для удаления.", true);
        } else if (!all && note == null) {
            feedback("Сначала выберите заметку в списке.", true);
        } else if (confirm(all ? "все заметки" : "заметку с ID " + note.id())) {
            applyRemoval(date, all ? null : note);
        }
    }

    /**
     * Запрашивает согласие пользователя перед изменением файла.
     * @param target описание удаляемых данных
     * @return true при явном подтверждении
     */
    private boolean confirm(String target) {
        String day = picker.getValue().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
        dialog.initOwner(list.getScene().getWindow());
        dialog.setTitle("Подтверждение удаления");
        dialog.setHeaderText("Удалить " + target + " за " + day + "?");
        dialog.setContentText("Отменить это действие после удаления нельзя.");
        ButtonType yes = new ButtonType("Удалить", ButtonBar.ButtonData.YES);
        ButtonType no = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getButtonTypes().setAll(yes, no);
        return dialog.showAndWait().orElse(no) == yes;
    }

    /**
     * Передаёт выбранную операцию хранилищу и обновляет список.
     * @param date открытый день
     * @param note запись для удаления или null для очистки
     */
    private void applyRemoval(LocalDate date, Note note) {
        try {
            if (note == null) {
                store.clearDay(date);
                LOG.info("Очищен день {}", date);
            } else {
                store.delete(date, note.id());
                LOG.info("Удалена заметка ID {} за {}", note.id(), date);
            }
            refresh();
        } catch (IllegalArgumentException e) {
            feedback(e.getMessage(), true);
        } catch (IOException | SecurityException e) {
            writeError(e);
        }
    }

    /**
     * Регистрирует ошибку записи без вывода текста заметки.
     * @param error ошибка файловой системы
     */
    private void writeError(Exception error) {
        LOG.error("Запись не выполнена", error);
        feedback("Не удалось сохранить изменения. Проверьте доступ к файлу.", true);
    }

    /**
     * Выводит результат операции под списком.
     * @param text сообщение
     * @param error признак ошибки ввода или записи
     */
    private void feedback(String text, boolean error) {
        message.setText(text);
        message.getStyleClass().setAll("label", error ? "error" : "counter");
    }
}
