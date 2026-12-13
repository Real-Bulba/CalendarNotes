package ru.notes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class NoteStoreTest {
    @TempDir Path dir;
    private Path file;
    private NoteStore store;
    private final LocalDate day = LocalDate.of(2026, 6, 12);
    private final LocalDate other = day.plusDays(1);

    @BeforeEach
    void prepare() throws IOException {
        file = dir.resolve("notes.tsv");
        store = new NoteStore(file);
    }

    @Test
    void startsEmpty() {
        assertTrue(store.forDay(day).isEmpty());
        assertFalse(Files.exists(file));
    }

    @Test
    void filtersByDay() throws IOException {
        Note first = store.add(day, "Утро");
        Note second = store.add(other, "Библиотека");
        Note third = store.add(day, "Вечер");
        assertEquals(List.of(first, third), store.forDay(day));
        assertEquals(List.of(second), store.forDay(other));
    }

    @Test
    void deletesOnlyRequestedId() throws IOException {
        Note a = store.add(day, "Позвонить");
        Note b = store.add(day, "Позвонить");
        assertNotEquals(a.id(), b.id());
        store.delete(day, a.id());
        assertEquals(List.of(b), new NoteStore(file).forDay(day));
    }

    @Test
    void rejectsWrongDay() throws IOException {
        Note n = store.add(other, "Практика");
        assertThrows(IllegalArgumentException.class, () -> store.delete(day, n.id()));
        assertEquals(List.of(n), store.forDay(other));
    }

    @Test
    void clearsOneDayOnly() throws IOException {
        store.add(day, "А");
        store.add(day, "Б");
        Note keep = store.add(other, "В");
        store.clearDay(day);
        NoteStore reopened = new NoteStore(file);
        assertTrue(reopened.forDay(day).isEmpty());
        assertEquals(List.of(keep), reopened.forDay(other));
    }

    @Test
    void keepsCounter() throws IOException {
        Note old = store.add(day, "До");
        store.clearDay(day);
        Note next = new NoteStore(file).add(day, "После");
        assertEquals(old.id() + 1, next.id());
    }

    @Test
    void keepsText() throws IOException {
        LocalDate leap = LocalDate.of(2024, 2, 29);
        Note note = store.add(leap, "Отчёт\t№ 2 | 10:30");
        assertEquals(List.of(note), new NoteStore(file).forDay(leap));
    }

    @Test
    void refusesBlank() throws IOException {
        assertThrows(IllegalArgumentException.class, () -> store.add(day, "  "));
        assertEquals(1, store.add(day, "Первая").id());
    }

    @Test
    void checksLength() throws IOException {
        store.add(day, "а".repeat(250));
        assertThrows(IllegalArgumentException.class, () -> store.add(day, "а".repeat(251)));
        assertEquals(1, store.forDay(day).size());
    }

    @Test
    void rejectsLineBreak() {
        assertThrows(IllegalArgumentException.class, () -> store.add(day, "А\nБ"));
    }

    @Test
    void rejectsInvalidDate() throws IOException {
        String data = "1\n1\t2026-02-29\tТекст";
        Files.writeString(file, data);
        assertThrows(IOException.class, () -> new NoteStore(file));
        assertEquals(data, Files.readString(file));
    }

    @Test
    void rejectsDuplicateIds() throws IOException {
        Files.writeString(file, "2\n1\t2026-05-01\tА\n1\t2026-05-02\tБ");
        assertThrows(IOException.class, () -> new NoteStore(file));
    }

    @Test
    void preservesStateOnFailure() throws IOException {
        Files.createDirectory(file);
        assertThrows(IOException.class, () -> store.add(day, "Тест"));
        assertTrue(store.forDay(day).isEmpty());
        Files.delete(file);
        assertEquals(1, store.add(day, "Повтор").id());
    }
}
