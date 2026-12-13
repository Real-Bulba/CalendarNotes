package ru.notes;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HolidayServiceTest {
    private final LocalDate day = LocalDate.of(2026, 6, 12);

    @Test
    void namesHoliday() {
        assertEquals("Праздник РФ · День России", HolidayService.describe(day, "8"));
    }

    @Test
    void distinguishesWeekend() {
        assertEquals("Выходной · Праздника нет",
                HolidayService.describe(day.plusDays(1), "1"));
    }

    @Test
    void describesWorkDays() {
        assertTrue(HolidayService.describe(day.minusDays(1), "2").startsWith("Сокращённый"));
        assertTrue(HolidayService.describe(day.plusDays(3), "0").startsWith("Рабочий"));
    }

    @Test
    void checksJanuary() {
        LocalDate christmas = LocalDate.of(2026, 1, 7);
        assertEquals("Рождество Христово", HolidayService.holidayName(christmas));
        assertEquals("Новогодние каникулы", HolidayService.holidayName(christmas.plusDays(1)));
        assertEquals("", HolidayService.holidayName(christmas.plusDays(2)));
    }

    @Test
    void handlesUnknownCode() {
        assertTrue(HolidayService.describe(day, "101").contains("по справочнику"));
        assertTrue(HolidayService.describe(day.plusDays(1), "101").contains("не проверен"));
    }
}
