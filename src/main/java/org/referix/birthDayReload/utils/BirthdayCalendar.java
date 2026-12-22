package org.referix.birthDayReload.utils;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.ZoneId;
import java.util.logging.Logger;

/**
 * Єдине джерело "сьогоднішньої" дати: враховує часовий пояс із config.yml (currentDate).
 */
public class BirthdayCalendar {

    private volatile Clock clock;

    public BirthdayCalendar(Clock clock) {
        this.clock = clock;
    }

    public void setClock(Clock clock) {
        this.clock = clock;
    }

    public void setZone(String zoneId, Logger logger) {
        ZoneId zone = ZoneId.systemDefault();
        if (zoneId != null && !zoneId.isBlank()) {
            try {
                zone = ZoneId.of(zoneId.trim());
            } catch (DateTimeException e) {
                logger.warning("Unknown timezone in 'currentDate': " + zoneId + ". Using the server timezone " + zone + ".");
            }
        }
        clock = clock.withZone(zone);
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public boolean isBirthdayToday(LocalDate birthday) {
        return isBirthday(birthday, today());
    }

    /**
     * Народжених 29 лютого у невисокосний рік вітаємо 28 лютого.
     */
    public static boolean isBirthday(LocalDate birthday, LocalDate day) {
        return birthday != null && MonthDay.from(birthday).atYear(day.getYear()).equals(day);
    }
}
