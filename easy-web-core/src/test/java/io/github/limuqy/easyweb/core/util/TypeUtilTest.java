package io.github.limuqy.easyweb.core.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import static org.assertj.core.api.Assertions.*;

class TypeUtilTest {

    @Test
    void integerConvert_null_returnsNull() {
        assertThat(TypeUtil.integerConvert(null)).isNull();
    }

    @Test
    void integerConvert_fromInteger() {
        assertThat(TypeUtil.integerConvert(42)).isEqualTo(42);
    }

    @Test
    void integerConvert_fromLong() {
        assertThat(TypeUtil.integerConvert(100L)).isEqualTo(100);
    }

    @Test
    void integerConvert_fromString_valid() {
        assertThat(TypeUtil.integerConvert("123")).isEqualTo(123);
    }

    @Test
    void integerConvert_fromString_invalid_throwsException() {
        assertThatThrownBy(() -> TypeUtil.integerConvert("abc"))
                .hasMessageContaining("can not convert");
    }

    @Test
    void integerConvert_fromBigDecimal() {
        assertThat(TypeUtil.integerConvert(new BigDecimal("99"))).isEqualTo(99);
    }

    @Test
    void integerConvert_fromFloat() {
        assertThat(TypeUtil.integerConvert(3.14f)).isEqualTo(3);
    }

    @Test
    void integerConvert_fromDouble() {
        assertThat(TypeUtil.integerConvert(9.9)).isEqualTo(9);
    }

    @Test
    void integerConvert_fromBigInteger() {
        assertThat(TypeUtil.integerConvert(BigInteger.valueOf(50))).isEqualTo(50);
    }

    @Test
    void longConvert_null_returnsNull() {
        assertThat(TypeUtil.longConvert(null)).isNull();
    }

    @Test
    void longConvert_fromLong() {
        assertThat(TypeUtil.longConvert(999L)).isEqualTo(999L);
    }

    @Test
    void longConvert_fromInteger() {
        assertThat(TypeUtil.longConvert(77)).isEqualTo(77L);
    }

    @Test
    void longConvert_fromString_valid() {
        assertThat(TypeUtil.longConvert("5000")).isEqualTo(5000L);
    }

    @Test
    void longConvert_fromDouble() {
        assertThat(TypeUtil.longConvert(12.34)).isEqualTo(12L);
    }

    @Test
    void longConvert_fromBigDecimal() {
        assertThat(TypeUtil.longConvert(new BigDecimal("888"))).isEqualTo(888L);
    }

    @Test
    void longConvert_fromSqlDate() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2025-01-15");
        assertThat(TypeUtil.longConvert(sqlDate)).isEqualTo(sqlDate.getTime());
    }

    @Test
    void longConvert_fromTimestamp() {
        Timestamp ts = Timestamp.valueOf("2025-06-01 10:30:00");
        assertThat(TypeUtil.longConvert(ts)).isEqualTo(ts.getTime());
    }

    @Test
    void longConvert_fromTime() {
        Time time = Time.valueOf("12:00:00");
        assertThat(TypeUtil.longConvert(time)).isEqualTo(time.getTime());
    }

    @Test
    void doubleConvert_null_returnsNull() {
        assertThat(TypeUtil.doubleConvert(null)).isNull();
    }

    @Test
    void doubleConvert_fromInteger() {
        assertThat(TypeUtil.doubleConvert(42)).isEqualTo(42.0);
    }

    @Test
    void doubleConvert_fromString_valid() {
        assertThat(TypeUtil.doubleConvert("3.14")).isEqualTo(3.14);
    }

    @Test
    void doubleConvert_fromDouble() {
        assertThat(TypeUtil.doubleConvert(2.718)).isEqualTo(2.718);
    }

    @Test
    void doubleConvert_fromBigDecimal() {
        assertThat(TypeUtil.doubleConvert(new BigDecimal("1.5"))).isEqualTo(1.5);
    }

    @Test
    void floatConvert_null_returnsNull() {
        assertThat(TypeUtil.floatConvert(null)).isNull();
    }

    @Test
    void floatConvert_fromInteger() {
        assertThat(TypeUtil.floatConvert(10)).isEqualTo(10.0f);
    }

    @Test
    void floatConvert_fromFloat() {
        assertThat(TypeUtil.floatConvert(3.3f)).isEqualTo(3.3f);
    }

    @Test
    void stringConvert_null_returnsNull() {
        assertThat(TypeUtil.stringConvert(null)).isNull();
    }

    @Test
    void stringConvert_fromInteger() {
        assertThat(TypeUtil.stringConvert(42)).isEqualTo("42");
    }

    @Test
    void stringConvert_fromByteArray() {
        byte[] bytes = "hello".getBytes();
        assertThat(TypeUtil.stringConvert(bytes)).isEqualTo("hello");
    }

    @Test
    void dateConvert_null_returnsNull() {
        assertThat(TypeUtil.dateConvert(null)).isNull();
    }

    @Test
    void dateConvert_fromSqlDate() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2025-03-15");
        Date result = TypeUtil.dateConvert(sqlDate);
        assertThat(result).isNotNull();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        assertThat(sdf.format(result)).isEqualTo("2025-03-15");
    }

    @Test
    void dateConvert_fromLong() {
        long epoch = 1700000000000L;
        assertThat(TypeUtil.dateConvert(epoch).getTime()).isEqualTo(epoch);
    }

    @Test
    void dateConvert_fromString_yyyyMMdd() {
        Date result = TypeUtil.dateConvert("2025-06-30");
        assertThat(result).isNotNull();
    }

    @Test
    void dateConvert_fromString_timestamp() {
        long now = System.currentTimeMillis();
        Date result = TypeUtil.dateConvert(String.valueOf(now));
        assertThat(result.getTime()).isEqualTo(now);
    }

    @Test
    void dateConvert_unsupportedType_throwsException() {
        assertThatThrownBy(() -> TypeUtil.dateConvert(new Object()))
                .hasMessageContaining("can not convert");
    }

    @Test
    void convert_toBoolean_fromString() {
        assertThat(TypeUtil.convert("true", Boolean.class)).isTrue();
        assertThat(TypeUtil.convert("false", Boolean.class)).isFalse();
    }

    @Test
    void convert_toBoolean_fromInteger() {
        assertThat(TypeUtil.convert(1, Boolean.class)).isTrue();
        assertThat(TypeUtil.convert(0, Boolean.class)).isFalse();
    }

    @Test
    void convert_toBoolean_fromLong() {
        assertThat(TypeUtil.convert(1L, Boolean.class)).isTrue();
        assertThat(TypeUtil.convert(0L, Boolean.class)).isFalse();
    }

    @Test
    void convert_toBigDecimal() {
        assertThat(TypeUtil.convert(10, BigDecimal.class)).isEqualTo(BigDecimal.TEN);
        assertThat(TypeUtil.convert("99.99", BigDecimal.class)).isEqualTo(new BigDecimal("99.99"));
    }

    @Test
    void convert_null_returnsNull() {
        assertThat(TypeUtil.convert(null, Integer.class)).isNull();
    }

    @Test
    void convert_sameType_returnsSame() {
        String input = "hello";
        assertThat(TypeUtil.convert(input, String.class)).isSameAs(input);
    }

    @Test
    void convert_toTimestamp() {
        long now = System.currentTimeMillis();
        Timestamp ts = TypeUtil.convert(now, Timestamp.class);
        assertThat(ts.getTime()).isEqualTo(now);
    }

    @Test
    void isBasicType_correct() {
        assertThat(TypeUtil.isBasicType(Integer.class)).isTrue();
        assertThat(TypeUtil.isBasicType(String.class)).isTrue();
        assertThat(TypeUtil.isBasicType(Object.class)).isFalse();
    }

    @Test
    void dateParse_empty_returnsNull() {
        assertThat(TypeUtil.dateParse("")).isNull();
        assertThat(TypeUtil.dateParse(null)).isNull();
    }
}
