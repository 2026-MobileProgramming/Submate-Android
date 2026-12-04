package com.example.submate.core.util;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class UsageDateRange {
    private final long startMillis;
    private final long endMillis;
    private final boolean currentMonth;

    private UsageDateRange(long startMillis, long endMillis) {
        this(startMillis, endMillis, false);
    }

    private UsageDateRange(long startMillis, long endMillis, boolean currentMonth) {
        this.startMillis = startMillis;
        this.endMillis = endMillis;
        this.currentMonth = currentMonth;
    }

    public static UsageDateRange forMonth(Calendar month, long now) {
        Calendar start = (Calendar) month.clone();
        start.set(Calendar.DAY_OF_MONTH, 1);
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        Calendar end = (Calendar) start.clone();
        end.add(Calendar.MONTH, 1);
        end.set(Calendar.HOUR_OF_DAY, 0);
        long startMillis = start.getTimeInMillis();
        long endMillis = end.getTimeInMillis();
        return new UsageDateRange(startMillis, Math.min(endMillis, now),
                startMillis <= now && now < endMillis);
    }

    public UsageDateRange intersect(Calendar month, String startDate, String cancelDate, String createdAt) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        dateFormat.setLenient(false);
        dateFormat.setTimeZone(month.getTimeZone());
        Date start = parseDate(dateFormat, startDate);
        Date end = parseDate(dateFormat, cancelDate);
        if (start == null || (cancelDate != null && end == null)) {
            return null;
        }
        // The server's startDate is the first payment date.
        if (currentMonth && start.getTime() > endMillis
                && createdAt != null && createdAt.length() > 10 && createdAt.charAt(10) == 'T') {
            Date registeredDay = parseDate(dateFormat, createdAt.substring(0, 10));
            if (registeredDay != null && registeredDay.getTime() >= startMillis
                    && registeredDay.getTime() < endMillis) {
                start = registeredDay;
            }
        }
        long from = Math.max(startMillis, start.getTime());
        long until = end == null ? endMillis : Math.min(endMillis, end.getTime());
        return from < until ? new UsageDateRange(from, until) : null;
    }

    private static Date parseDate(SimpleDateFormat format, String value) {
        if (value == null || value.length() != 10) return null;
        ParsePosition position = new ParsePosition(0);
        Date date = format.parse(value, position);
        return position.getIndex() == value.length() ? date : null;
    }

    long getStartMillis() {
        return startMillis;
    }

    long getEndMillis() {
        return endMillis;
    }

    boolean contains(long start, long end) {
        return start >= startMillis && start < endMillis && end <= endMillis;
    }
}
