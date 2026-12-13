package ru.notes;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;

/** Строка списка с номером за день, постоянным ID и текстом. */
class NoteCell extends ListCell<Note> {
    private final Label number = new Label();
    private final Label id = new Label();
    private final Label text = new Label();
    private final HBox row = new HBox(12, number, id, text);

    /** Задаёт ширину столбцов и включает перенос длинных строк. */
    NoteCell() {
        row.setAlignment(Pos.CENTER_LEFT);
        number.setMinWidth(38);
        id.setMinWidth(76);
        id.getStyleClass().add("identifier");
        text.setWrapText(true);
        text.prefWidthProperty().bind(widthProperty().subtract(188));
        text.setMinHeight(USE_PREF_SIZE);
    }

    /**
     * Обновляет строку при прокрутке или изменении набора заметок.
     * @param note заметка текущей строки
     * @param empty признак незанятой строки
     */
    @Override
    protected void updateItem(Note note, boolean empty) {
        super.updateItem(note, empty);
        if (empty || note == null) {
            setGraphic(null);
            return;
        }
        number.setText(String.valueOf(getIndex() + 1));
        id.setText(String.valueOf(note.id()));
        text.setText(note.text());
        setGraphic(row);
    }
}
