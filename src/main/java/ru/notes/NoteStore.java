package ru.notes;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Хранит заметки одного пользователя в порядке добавления. */
public class NoteStore {
    private final Path file;
    private List<Note> notes = new ArrayList<>();
    private long lastId;

    /**
     * Открывает существующий файл или создаёт пустой список в памяти.
     * @param file путь к файлу
     * @throws IOException если данные нельзя прочитать
     */
    public NoteStore(Path file) throws IOException {
        this.file = file.toAbsolutePath();
        if (Files.notExists(this.file)) {
            return;
        }
        List<String> lines = Files.readAllLines(this.file);
        try {
            lastId = Long.parseLong(lines.get(0));
            notes = lines.stream().skip(1).map(Note::parse).toList();
            checkIds();
        } catch (RuntimeException e) {
            throw new IOException("Повреждён файл заметок.", e);
        }
    }

    /** Проверяет границы и уникальность идентификаторов. */
    private void checkIds() {
        long count = notes.stream().map(Note::id).distinct().count();
        if (lastId < 0 || count != notes.size()
                || notes.stream().anyMatch(n -> n.id() > lastId)) {
            throw new IllegalArgumentException("Ошибка нумерации.");
        }
    }

    /**
     * Выбирает записи одного дня в исходном порядке.
     * @param date дата отбора
     * @return список заметок выбранного дня
     */
    public List<Note> forDay(LocalDate date) {
        return notes.stream().filter(n -> n.date().equals(date)).toList();
    }

    /**
     * Назначает следующий ID и сохраняет запись.
     * @param date день в календаре
     * @param text текст из поля ввода
     * @return добавленная заметка
     * @throws IOException при ошибке записи
     */
    public Note add(LocalDate date, String text) throws IOException {
        Note note = new Note(lastId + 1, date, text);
        List<Note> copy = new ArrayList<>(notes);
        copy.add(note);
        save(copy, note.id());
        return note;
    }

    /**
     * Удаляет одну запись с проверкой даты и идентификатора.
     * @param date открытый день
     * @param id идентификатор заметки
     * @throws IOException при ошибке записи
     */
    public void delete(LocalDate date, long id) throws IOException {
        List<Note> rest = notes.stream()
                .filter(n -> !n.date().equals(date) || n.id() != id).toList();
        if (rest.size() == notes.size()) {
            throw new IllegalArgumentException("Заметка не найдена.");
        }
        save(rest, lastId);
    }

    /**
     * Удаляет записи только за выбранное число.
     * @param date день для очистки
     * @throws IOException при ошибке записи
     */
    public void clearDay(LocalDate date) throws IOException {
        List<Note> rest = notes.stream()
                .filter(n -> !n.date().equals(date)).toList();
        if (rest.size() != notes.size()) {
            save(rest, lastId);
        }
    }

    /**
     * Меняет список в памяти лишь после успешной замены файла.
     * @param next новое содержимое списка
     * @param counter последний выданный ID
     * @throws IOException при отказе файловой системы
     */
    private void save(List<Note> next, long counter) throws IOException {
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), "notes-", ".tmp");
        try {
            List<String> lines = new ArrayList<>();
            lines.add(Long.toString(counter));
            next.stream().map(Note::toLine).forEach(lines::add);
            Files.write(temp, lines);
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
            notes = next;
            lastId = counter;
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
