package ru.notes;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class NoteStore {
    private final Path file;
    private List<Note> notes = new ArrayList<>();
    private long lastId;

    /** Читает счётчик ID из первой строки файла, затем сами заметки. */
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

    /** Проверяет, что ID не повторяются и не превышают счётчик. */
    private void checkIds() {
        long count = notes.stream().map(Note::id).distinct().count();
        if (lastId < 0 || count != notes.size()
                || notes.stream().anyMatch(n -> n.id() > lastId)) {
            throw new IllegalArgumentException("Ошибка нумерации.");
        }
    }

    /** Сохраняет порядок добавления заметок за день. */
    public List<Note> forDay(LocalDate date) {
        return notes.stream().filter(n -> n.date().equals(date)).toList();
    }

    /** Выдаёт новый ID только при успешном сохранении. */
    public Note add(LocalDate date, String text) throws IOException {
        Note note = new Note(lastId + 1, date, text);
        List<Note> copy = new ArrayList<>(notes);
        copy.add(note);
        save(copy, note.id());
        return note;
    }

    /** Удаляет запись, если совпали и дата, и ID. */
    public void delete(LocalDate date, long id) throws IOException {
        List<Note> rest = notes.stream()
                .filter(n -> !n.date().equals(date) || n.id() != id).toList();
        if (rest.size() == notes.size()) {
            throw new IllegalArgumentException("Заметка не найдена.");
        }
        save(rest, lastId);
    }

    /** Очищает день без сброса счётчика ID. */
    public void clearDay(LocalDate date) throws IOException {
        List<Note> rest = notes.stream()
                .filter(n -> !n.date().equals(date)).toList();
        if (rest.size() != notes.size()) {
            save(rest, lastId);
        }
    }

    /** Сначала заменяет файл и только потом обновляет список в памяти. */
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
