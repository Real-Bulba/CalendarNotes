package ru.notes;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Проверка календаря на известных ответах без внешней сети. */
class HolidayServiceTest {
    private final LocalDate day = LocalDate.of(2026, 6, 12);

    /** Для праздничного кода требуется название. */
    @Test
    void namesHoliday() {
        assertEquals("Праздник РФ · День России", HolidayService.describe(day, "8"));
    }

    /** Выходной после праздника не получает его название. */
    @Test
    void distinguishesWeekend() {
        assertEquals("Выходной · Праздника нет",
                HolidayService.describe(day.plusDays(1), "1"));
    }

    /** Проверяет два типа рабочих дней. */
    @Test
    void describesWorkDays() {
        assertTrue(HolidayService.describe(day.minusDays(1), "2").startsWith("Сокращённый"));
        assertTrue(HolidayService.describe(day.plusDays(3), "0").startsWith("Рабочий"));
    }

    /** Отделяет Рождество от остальных январских праздников. */
    @Test
    void checksJanuary() {
        LocalDate christmas = LocalDate.of(2026, 1, 7);
        assertEquals("Рождество Христово", HolidayService.holidayName(christmas));
        assertEquals("Новогодние каникулы", HolidayService.holidayName(christmas.plusDays(1)));
        assertEquals("", HolidayService.holidayName(christmas.plusDays(2)));
    }

    /** Не трактует ошибку сервиса как признак рабочего дня. */
    @Test
    void handlesUnknownCode() {
        assertTrue(HolidayService.describe(day, "101").contains("по справочнику"));
        assertTrue(HolidayService.describe(day.plusDays(1), "101").contains("не проверен"));
    }
}
