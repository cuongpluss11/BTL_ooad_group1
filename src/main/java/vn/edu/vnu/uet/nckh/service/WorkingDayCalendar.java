package vn.edu.vnu.uet.nckh.service;

import java.time.*;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import vn.edu.vnu.uet.nckh.persistence.AdminDB;

@Component
class WorkingDayCalendar {
    private final AdminDB db;

    WorkingDayCalendar(AdminDB db) {
        this.db = db;
    }

    LocalDateTime seventhWorkingDay(LocalDateTime published) {
        String raw = db.getConfigValue("working_day_holidays").orElse("");
        Set<String> holidays = raw.isBlank()
                ? Set.of()
                : Arrays.stream(raw.split(","))
                        .map(String::strip)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toSet());
        LocalDate day = published.toLocalDate();
        int counted = 0;
        while (counted < 7) {
            day = day.plusDays(1);
            if (!Set.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY).contains(day.getDayOfWeek())
                    && !holidays.contains(day.toString())
                    && !holidays.contains(day.toString().substring(5))) counted++;
        }
        return day.plusDays(1).atStartOfDay();
    }
}
