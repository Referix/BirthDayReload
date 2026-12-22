package org.referix.birthDayReload.utils;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BirthdayCalendarTest {

    @Test
    void leapDayIsCelebratedEveryYear() {
        LocalDate leap = LocalDate.of(2000, 2, 29);
        assertTrue(BirthdayCalendar.isBirthday(leap, LocalDate.of(2027, 2, 28)));
        assertFalse(BirthdayCalendar.isBirthday(leap, LocalDate.of(2027, 3, 1)));
        assertTrue(BirthdayCalendar.isBirthday(leap, LocalDate.of(2028, 2, 29)));
        assertFalse(BirthdayCalendar.isBirthday(leap, LocalDate.of(2028, 2, 28)));
    }
}
