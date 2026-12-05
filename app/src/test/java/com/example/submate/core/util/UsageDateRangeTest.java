package com.example.submate.core.util;

import org.junit.Test;

import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class UsageDateRangeTest {
    @Test
    public void excludesMonthsOutsideSubscriptionAndUnknownStarts() {
        Calendar month = date(Calendar.MARCH, 1);
        UsageDateRange range = UsageDateRange.forMonth(month, date(Calendar.MAY, 1).getTimeInMillis());

        assertNull(range.intersect(month, "2026-04-01", null, "2026-04-01T12:00:00"));
        assertNull(range.intersect(month, "2026-01-01", "2026-03-01", null));
        assertNull(range.intersect(month, null, null, null));
    }

    @Test
    public void includesWholeBucketsBetweenStartAndExclusiveCancellation() {
        Calendar month = date(Calendar.MARCH, 1);
        UsageDateRange range = UsageDateRange.forMonth(month, date(Calendar.MAY, 1).getTimeInMillis())
                .intersect(month, "2026-03-10", "2026-03-20", null);
        long start = date(Calendar.MARCH, 10).getTimeInMillis();
        long cancel = date(Calendar.MARCH, 20).getTimeInMillis();

        assertEquals(start, range.getStartMillis());
        assertEquals(cancel, range.getEndMillis());
        assertTrue(range.contains(start, cancel));
        assertFalse(range.contains(start - 1, start + 1));
        assertFalse(range.contains(cancel, cancel + 1));
    }

    @Test
    public void excludesFutureStartsInCurrentMonth() {
        Calendar month = date(Calendar.MARCH, 1);
        UsageDateRange range = UsageDateRange.forMonth(month, date(Calendar.MARCH, 15).getTimeInMillis());

        assertNull(range.intersect(month, "2026-03-16", null, null));
        assertNull(range.intersect(month, "2026-03-16", null, "2026-03-16T12:00:00"));
    }

    @Test
    public void includesCurrentMonthRegistrationBeforeFirstPayment() {
        Calendar month = date(Calendar.MARCH, 1);
        UsageDateRange range = UsageDateRange.forMonth(month, date(Calendar.MARCH, 15).getTimeInMillis())
                .intersect(month, "2026-03-20", null, "2026-03-05T12:00:00");

        assertEquals(date(Calendar.MARCH, 5).getTimeInMillis(), range.getStartMillis());
    }

    @Test
    public void keepsRegistrationStartWhenReviewingPastMonthsAfterCancellation() {
        Calendar march = date(Calendar.MARCH, 1);
        Calendar april = date(Calendar.APRIL, 1);
        long now = date(Calendar.MAY, 1).getTimeInMillis();
        UsageDateRange marchUsage = UsageDateRange.forMonth(march, now)
                .intersect(march, "2026-03-20", "2026-04-10", "2026-03-05T12:00:00");
        UsageDateRange aprilUsage = UsageDateRange.forMonth(april, now)
                .intersect(april, "2026-03-20", "2026-04-10", "2026-03-05T12:00:00");

        assertEquals(date(Calendar.MARCH, 5).getTimeInMillis(), marchUsage.getStartMillis());
        assertEquals(april.getTimeInMillis(), marchUsage.getEndMillis());
        assertEquals(april.getTimeInMillis(), aprilUsage.getStartMillis());
        assertEquals(date(Calendar.APRIL, 10).getTimeInMillis(), aprilUsage.getEndMillis());
    }

    @Test
    public void includesStartBeforeRegistrationAndStopsAtCancellation() {
        Calendar november = date(Calendar.NOVEMBER, 1);
        Calendar december = date(Calendar.DECEMBER, 1);
        long now = date(Calendar.DECEMBER, 20).getTimeInMillis();
        UsageDateRange novemberUsage = UsageDateRange.forMonth(november, now)
                .intersect(november, "2026-11-12", "2026-12-05", "2026-12-03T16:54:03");
        UsageDateRange decemberUsage = UsageDateRange.forMonth(december, now)
                .intersect(december, "2026-11-12", "2026-12-05", "2026-12-03T16:54:03");
        long cancellation = date(Calendar.DECEMBER, 5).getTimeInMillis();

        assertEquals(date(Calendar.NOVEMBER, 12).getTimeInMillis(), novemberUsage.getStartMillis());
        assertEquals(december.getTimeInMillis(), novemberUsage.getEndMillis());
        assertEquals(cancellation, decemberUsage.getEndMillis());
        assertFalse(decemberUsage.contains(cancellation, cancellation + 1));
        assertNull(UsageDateRange.forMonth(december, now)
                .intersect(december, "2026-11-12", "2026-12-01", "2026-12-03T16:54:03"));
    }

    @Test
    public void firstPaymentInPreviousMonthKeepsCurrentMonthEligible() {
        Calendar month = date(Calendar.MARCH, 1);
        UsageDateRange range = UsageDateRange.forMonth(month, date(Calendar.MARCH, 15).getTimeInMillis())
                .intersect(month, "2026-02-20", null, "2026-02-05T12:00:00");

        assertEquals(month.getTimeInMillis(), range.getStartMillis());
    }

    private static Calendar date(int month, int day) {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Seoul"));
        calendar.clear();
        calendar.set(2026, month, day);
        return calendar;
    }
}
