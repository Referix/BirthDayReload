package org.referix.birthDayReload.utils.luckperm;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class LuckPermTest {

    @Test
    void parsesDurations() {
        assertEquals(Duration.ofDays(90), LuckPerm.parseDuration("3mo"));
        assertEquals(Duration.ofMinutes(3), LuckPerm.parseDuration("3m"));
        assertEquals(Duration.ofDays(7), LuckPerm.parseDuration("7d"));
        assertEquals(Duration.ofHours(26), LuckPerm.parseDuration("1d2h"));
        assertNull(LuckPerm.parseDuration("forever"));
    }
}
