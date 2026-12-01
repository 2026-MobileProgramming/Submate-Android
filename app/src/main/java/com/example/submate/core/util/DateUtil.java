package com.example.submate.core.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

/**
 * 날짜를 "1970-01-01부터 며칠째인지"(epochDay)로 바꿔서 날짜 차이를 쉽게 계산하게 해줍니다.
 * 시각·서머타임의 영향을 받지 않도록 계산은 항상 UTC 자정 기준으로 합니다.
 */
public final class DateUtil {
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private DateUtil() {
    }

    /** 기기 시간대 기준 오늘 */
    public static long todayEpochDay() {
        Calendar now = Calendar.getInstance();
        Calendar utc = Calendar.getInstance(UTC, Locale.US);
        utc.clear();
        utc.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        return TimeUnit.MILLISECONDS.toDays(utc.getTimeInMillis());
    }

    /** yyyy-MM-dd 문자열을 epochDay로 바꿉니다. 비어 있거나 형식이 다르면 null */
    public static Long parseEpochDay(String date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        format.setTimeZone(UTC);
        format.setLenient(false);
        try {
            Date parsed = format.parse(date);
            return parsed == null ? null : TimeUnit.MILLISECONDS.toDays(parsed.getTime());
        } catch (ParseException e) {
            return null;
        }
    }

    /** ex) 10/11 */
    public static String formatMonthDay(long epochDay) {
        SimpleDateFormat format = new SimpleDateFormat("M/d", Locale.US);
        format.setTimeZone(UTC);
        return format.format(new Date(TimeUnit.DAYS.toMillis(epochDay)));
    }
}
