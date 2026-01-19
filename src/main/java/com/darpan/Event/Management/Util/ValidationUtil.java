package com.darpan.Event.Management.Util;

import java.time.Instant;

public class ValidationUtil {

    private static final long SIX_HOURS_MS = 6 * 60 * 60 * 1000;
    private static final long FIFTEEN_MINUTES_MS = 15 * 60 * 1000;

    public static String validateDuration(long durationMs) {
        if (durationMs < 0 || durationMs > SIX_HOURS_MS) {
            return "INVALID_DURATION";
        }
        return null;
    }

    public static String validateEventTime(Instant eventTime) {
        Instant now = Instant.now();

        if (eventTime.isAfter(now.plusMillis(FIFTEEN_MINUTES_MS))) {
            return "FUTURE_EVENT_TIME";
        }
        return null;
    }
}
