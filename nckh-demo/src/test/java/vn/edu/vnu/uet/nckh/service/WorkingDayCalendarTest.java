package vn.edu.vnu.uet.nckh.service;

import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WorkingDayCalendarTest {

    @Test
    void skipsWeekendsFixedAndLunarHolidays() {
        AdminDB db = mock(AdminDB.class);
        when(db.getConfigValue("working_day_holidays"))
            .thenReturn(Optional.of("01-01,04-30,05-01,09-02,2026-04-28"));
        var calendar = new WorkingDayCalendar(db);

        // Published Mon 2026-04-27 10:00 ->
        // 04-28 (lunar holiday), 04-29 (1), 04-30 (holiday), 05-01 (holiday),
        // 05-02 Sat, 05-03 Sun, 05-04 (2), 05-05 (3), 05-06 (4), 05-07 (5),
        // 05-08 (6), 05-09 Sat, 05-10 Sun, 05-11 (7) -> closes 2026-05-12T00:00
        LocalDateTime closes = calendar.seventhWorkingDay(LocalDateTime.of(2026, 4, 27, 10, 0));
        assertEquals(LocalDateTime.of(2026, 5, 12, 0, 0), closes);
    }

    @Test
    void skipsWeekendsWhenNoHolidaysConfigured() {
        AdminDB db = mock(AdminDB.class);
        when(db.getConfigValue("working_day_holidays")).thenReturn(Optional.empty());
        var calendar = new WorkingDayCalendar(db);

        // Published Mon 2026-06-01 -> working days: Jun 2,3,4,5, (6,7 weekend), 8,9,10 -> closes Jun 11 00:00
        LocalDateTime closes = calendar.seventhWorkingDay(LocalDateTime.of(2026, 6, 1, 9, 30));
        assertEquals(LocalDateTime.of(2026, 6, 11, 0, 0), closes);
    }
}
