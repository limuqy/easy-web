package io.github.limuqy.easyweb.core.util;

import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link DateUtil}.
 */
class DateUtilTest {

    // ========================================
    // timestamp()
    // ========================================

    @Test
    void timestamp_now_returnsCurrentTime() {
        assertThat(DateUtil.timestamp()).isNotNull();
    }

    @Test
    void timestamp_withMillis_returnsTimestamp() {
        long now = System.currentTimeMillis();
        Timestamp ts = DateUtil.timestamp(now);
        assertThat(ts).isNotNull();
        assertThat(ts.getTime()).isEqualTo(now);
    }

    @Test
    void currentTimeMillis_returnsPositive() {
        assertThat(DateUtil.currentTimeMillis()).isPositive();
    }

    // ========================================
    // timestampToString
    // ========================================

    @Test
    void timestampToString_validInstant_returnsFormattedString() {
        Instant instant = ZonedDateTime.of(2025, 6, 15, 10, 30, 0, 0, ZoneId.of("Asia/Shanghai"))
                .toInstant();
        String result = DateUtil.timestampToString(instant, "Asia/Shanghai",
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        assertThat(result).isEqualTo("2025-06-15 10:30:00");
    }

    @Test
    void timestampToString_nullInstant_returnsEmpty() {
        assertThat(DateUtil.timestampToString((Instant) null)).isEmpty();
    }

    @Test
    void timestampToString_nullZoneId_returnsNotEmpty() {
        Instant instant = Instant.ofEpochMilli(1718000000000L);
        String result = DateUtil.timestampToString(instant, null);
        assertThat(result).isNotEmpty();
    }

    @Test
    void timestampToString_validTimestamp_returnsFormattedString() {
        Timestamp timestamp = new Timestamp(
                ZonedDateTime.of(2025, 6, 15, 10, 30, 0, 0, ZoneId.of("Asia/Shanghai"))
                        .toInstant().toEpochMilli());
        String result = DateUtil.timestampToString(timestamp, "Asia/Shanghai",
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        assertThat(result).isEqualTo("2025-06-15 10:30:00");
    }

    @Test
    void timestampToString_zeroTimestamp_returnsEmpty() {
        assertThat(DateUtil.timestampToString(new Timestamp(0))).isEmpty();
    }

    @Test
    void timestampToString_nullTimestamp_returnsEmpty() {
        assertThat(DateUtil.timestampToString((Timestamp) null)).isEmpty();
    }

    @Test
    void timestampToString_withFormatter_usesFormat() {
        Timestamp timestamp = new Timestamp(
                ZonedDateTime.of(2025, 6, 15, 10, 30, 0, 0, ZoneId.of("Asia/Shanghai"))
                        .toInstant().toEpochMilli());
        String result = DateUtil.timestampToString(timestamp,
                DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        assertThat(result).isEqualTo("2025/06/15");
    }

    @Test
    void timestampToDateString_validTimestamp_returnsDateOnly() {
        Timestamp timestamp = new Timestamp(
                ZonedDateTime.of(2025, 6, 15, 10, 30, 0, 0, ZoneId.of("Asia/Shanghai"))
                        .toInstant().toEpochMilli());
        String result = DateUtil.timestampToDateString(timestamp);
        assertThat(result).isEqualTo("2025-06-15");
    }

    // ========================================
    // addDays
    // ========================================

    @Test
    void addDays_positiveDays_incrementsCorrectly() {
        Timestamp base = new Timestamp(
                ZonedDateTime.of(2025, 1, 15, 0, 0, 0, 0, ZoneId.of("Asia/Shanghai"))
                        .toInstant().toEpochMilli());
        Timestamp result = DateUtil.addDays(base, 5);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Shanghai"));
        cal.setTimeInMillis(result.getTime());
        assertThat(cal.get(Calendar.DAY_OF_MONTH)).isEqualTo(20);
    }

    @Test
    void addDays_negativeDays_decrementsCorrectly() {
        Timestamp base = new Timestamp(
                ZonedDateTime.of(2025, 1, 15, 0, 0, 0, 0, ZoneId.of("Asia/Shanghai"))
                        .toInstant().toEpochMilli());
        Timestamp result = DateUtil.addDays(base, -5);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Shanghai"));
        cal.setTimeInMillis(result.getTime());
        assertThat(cal.get(Calendar.DAY_OF_MONTH)).isEqualTo(10);
    }

    @Test
    void addDays_nullTimestamp_returnsNull() {
        assertThat(DateUtil.addDays(null, 5)).isNull();
    }

    // ========================================
    // getQuarter
    // ========================================

    @Test
    void getQuarter_january_returns1() {
        Date date = new Date(
                ZonedDateTime.of(2025, 1, 15, 10, 0, 0, 0, ZoneId.systemDefault())
                        .toInstant().toEpochMilli());
        assertThat(DateUtil.getQuarter(date)).isEqualTo(1);
    }

    @Test
    void getQuarter_august_returns3() {
        Date date = new Date(
                ZonedDateTime.of(2025, 8, 15, 10, 0, 0, 0, ZoneId.systemDefault())
                        .toInstant().toEpochMilli());
        assertThat(DateUtil.getQuarter(date)).isEqualTo(3);
    }

    @Test
    void getQuarter_december_returns4() {
        Date date = new Date(
                ZonedDateTime.of(2025, 12, 15, 10, 0, 0, 0, ZoneId.systemDefault())
                        .toInstant().toEpochMilli());
        assertThat(DateUtil.getQuarter(date)).isEqualTo(4);
    }

    // ========================================
    // getYearBounds
    // ========================================

    @Test
    void getYearBounds_validYear_returnsStartAndEnd() {
        Timestamp[] bounds = DateUtil.getYearBounds("UTC", "2025");
        assertThat(bounds).hasSize(2);
        assertThat(bounds[0]).isNotNull();
        assertThat(bounds[1]).isNotNull();
        // bound[0] should be Jan 1, bound[1] should be Dec 31
        Calendar startCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        startCal.setTimeInMillis(bounds[0].getTime());
        assertThat(startCal.get(Calendar.MONTH)).isEqualTo(Calendar.JANUARY);
        assertThat(startCal.get(Calendar.DAY_OF_MONTH)).isEqualTo(1);

        Calendar endCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        endCal.setTimeInMillis(bounds[1].getTime());
        assertThat(endCal.get(Calendar.MONTH)).isEqualTo(Calendar.DECEMBER);
        assertThat(endCal.get(Calendar.DAY_OF_MONTH)).isEqualTo(31);
    }

    @Test
    void getYearBounds_nullTimezone_defaultsToAsiaShanghai() {
        Timestamp[] bounds = DateUtil.getYearBounds(null, "2025");
        assertThat(bounds).hasSize(2);
        assertThat(bounds[0]).isNotNull();
        assertThat(bounds[1]).isNotNull();
    }

    // ========================================
    // convertTimestamp
    // ========================================

    @Test
    void convertTimestamp_millisToSeconds_convertsCorrectly() {
        Long result = DateUtil.convertTimestamp(10000L, true, false);
        assertThat(result).isEqualTo(10L);
    }

    @Test
    void convertTimestamp_secondsToMillis_convertsCorrectly() {
        Long result = DateUtil.convertTimestamp(10L, false, true);
        assertThat(result).isEqualTo(10000L);
    }

    @Test
    void convertTimestamp_sameUnit_unchanged() {
        assertThat(DateUtil.convertTimestamp(1000L, true, true)).isEqualTo(1000L);
        assertThat(DateUtil.convertTimestamp(10L, false, false)).isEqualTo(10L);
    }

    @Test
    void convertTimestamp_null_returnsNull() {
        assertThat(DateUtil.convertTimestamp(null, true, false)).isNull();
    }

    // ========================================
    // dateToTimestamp / before
    // ========================================

    @Test
    void dateToTimestamp_validDate_returnsTimestamp() {
        Date date = new Date();
        Timestamp ts = DateUtil.dateToTimestamp(date);
        assertThat(ts).isNotNull();
        assertThat(ts.getTime()).isEqualTo(date.getTime());
    }

    @Test
    void dateToTimestamp_nullDate_returnsNull() {
        assertThat(DateUtil.dateToTimestamp(null)).isNull();
    }

    @Test
    void before_earlierTimestamp_returnsTrue() {
        Timestamp t1 = new Timestamp(1000L);
        Timestamp t2 = new Timestamp(2000L);
        assertThat(DateUtil.before(t1, t2)).isTrue();
    }

    @Test
    void before_laterTimestamp_returnsFalse() {
        Timestamp t1 = new Timestamp(2000L);
        Timestamp t2 = new Timestamp(1000L);
        assertThat(DateUtil.before(t1, t2)).isFalse();
    }

    @Test
    void before_nullTimestamp_returnsFalse() {
        assertThat(DateUtil.before(null, new Timestamp(1000L))).isFalse();
        assertThat(DateUtil.before(new Timestamp(1000L), null)).isFalse();
    }

    // ========================================
    // getCurrentYear / currentBrowserTimeMillis
    // ========================================

    @Test
    void getCurrentYear_returnsFourDigit() {
        Integer year = DateUtil.getCurrentYear();
        assertThat(year).isNotNull();
        assertThat(year).isGreaterThanOrEqualTo(2026);
    }

    @Test
    void currentBrowserTimeMillis_returnsPositive() {
        assertThat(DateUtil.currentBrowserTimeMillis()).isPositive();
    }

    // ========================================
    // dateStrParseTimestamp / dateTimeStrParseTimestamp
    // ========================================

    @Test
    void dateStrParseTimestamp_validDate_returnsTimestamp() {
        Timestamp ts = DateUtil.dateStrParseTimestamp("2025-06-15");
        assertThat(ts).isNotNull();
    }

    @Test
    void dateStrParseTimestamp_blank_returnsNull() {
        assertThat(DateUtil.dateStrParseTimestamp("")).isNull();
        assertThat(DateUtil.dateStrParseTimestamp(null)).isNull();
    }

    @Test
    void dateTimeStrParseTimestamp_validDateTime_returnsTimestamp() {
        Timestamp ts = DateUtil.dateTimeStrParseTimestamp("2025-06-15 10:30:00");
        assertThat(ts).isNotNull();
    }

    // ========================================
    // getStartOrEndTime
    // ========================================

    @Test
    void getStartOrEndTime_start_returnsMidnight() {
        Timestamp start = DateUtil.getStartOrEndTime(true);
        assertThat(start).isNotNull();
    }

    @Test
    void getStartOrEndTime_end_returnsEndOfDay() {
        Timestamp end = DateUtil.getStartOrEndTime(false);
        assertThat(end).isNotNull();
    }

    // ========================================
    // getWeekYear
    // ========================================

    @Test
    void getWeekYear_validDate_returnsWeekNumber() {
        Date date = new Date();
        int week = DateUtil.getWeekYear(date);
        assertThat(week).isBetween(1, 53);
    }

    // ========================================
    // dateStringToTimestamp / timeStringToTimestamp
    // ========================================

    @Test
    void dateStringToTimestamp_valid_returnsTimestamp() {
        Timestamp ts = DateUtil.dateStringToTimestamp("2025-06-15");
        assertThat(ts).isNotNull();

        // Verify it's midnight Asia/Shanghai
        java.util.Calendar cal = java.util.Calendar.getInstance(TimeZone.getTimeZone("Asia/Shanghai"));
        cal.setTimeInMillis(ts.getTime());
        assertThat(cal.get(java.util.Calendar.YEAR)).isEqualTo(2025);
        assertThat(cal.get(java.util.Calendar.MONTH)).isEqualTo(java.util.Calendar.JUNE);
        assertThat(cal.get(java.util.Calendar.DAY_OF_MONTH)).isEqualTo(15);
        assertThat(cal.get(java.util.Calendar.HOUR_OF_DAY)).isEqualTo(0);
    }

    @Test
    void dateStringToTimestamp_blank_returnsNull() {
        assertThat(DateUtil.dateStringToTimestamp("")).isNull();
        assertThat(DateUtil.dateStringToTimestamp(null)).isNull();
    }

    @Test
    void timeStringToTimestamp_valid_returnsTimestamp() {
        Timestamp ts = DateUtil.timeStringToTimestamp("1718000000000");
        assertThat(ts).isNotNull();
        assertThat(ts.getTime()).isEqualTo(1718000000000L);
    }

    @Test
    void timeStringToTimestamp_empty_returnsNull() {
        assertThat(DateUtil.timeStringToTimestamp("")).isNull();
        assertThat(DateUtil.timeStringToTimestamp(null)).isNull();
    }
}
