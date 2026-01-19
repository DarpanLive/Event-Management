package com.darpan.Event.Management.Util;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class DateUtil {

    public static double hoursBetween(Instant start, Instant end) {
        long seconds = ChronoUnit.SECONDS.between(start, end);
        return seconds / 3600.0;
    }


    public static Instant nowUtc() {
        return Instant.now();
    }
}
