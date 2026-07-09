package io.github.limuqy.easyweb.core.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link ConversionUtil}.
 */
class ConversionUtilTest {

    // ========================================
    // encode
    // ========================================

    @Test
    void encode_zero_returns0() {
        assertThat(ConversionUtil.encode(0L)).isEqualTo("0");
    }

    @Test
    void encode_1_returns1() {
        assertThat(ConversionUtil.encode(1L)).isEqualTo("1");
    }

    @Test
    void encode_9_returns9() {
        assertThat(ConversionUtil.encode(9L)).isEqualTo("9");
    }

    @Test
    void encode_10_returnsA() {
        assertThat(ConversionUtil.encode(10L)).isEqualTo("A");
    }

    @Test
    void encode_36_returnsa() {
        assertThat(ConversionUtil.encode(36L)).isEqualTo("a");
    }

    @Test
    void encode_62_returnsPlus() {
        // chars: 0-9 (0-9), A-Z (10-35), a-z (36-61), + (62), / (63)
        assertThat(ConversionUtil.encode(62L)).isEqualTo("+");
    }

    @Test
    void encode_63_returnsSlash() {
        assertThat(ConversionUtil.encode(63L)).isEqualTo("/");
    }

    @Test
    void encode_64_returns10() {
        // 进位：64 = 1*64 + 0 → "10"
        assertThat(ConversionUtil.encode(64L)).isEqualTo("10");
    }

    @Test
    void encode_4095_returnsBasetMax() {
        // 4095 = 63*64 + 63 → "//"
        assertThat(ConversionUtil.encode(4095L)).isEqualTo("//");
    }

    // ========================================
    // decode
    // ========================================

    @Test
    void decode_zero_returns0() {
        assertThat(ConversionUtil.decode("0")).isEqualTo(0L);
    }

    @Test
    void decode_A_returns10() {
        assertThat(ConversionUtil.decode("A")).isEqualTo(10L);
    }

    @Test
    void decode_a_returns36() {
        assertThat(ConversionUtil.decode("a")).isEqualTo(36L);
    }

    @Test
    void decode_slash_returns63() {
        assertThat(ConversionUtil.decode("/")).isEqualTo(63L);
    }

    @Test
    void decode_10_returns64() {
        assertThat(ConversionUtil.decode("10")).isEqualTo(64L);
    }

    @Test
    void decode_100_returns4096() {
        // "100" = 1*64^2 + 0*64 + 0 = 4096
        assertThat(ConversionUtil.decode("100")).isEqualTo(4096L);
    }

    @Test
    void encodeDecode_roundTrip_returnsOriginal() {
        long[] values = {0L, 1L, 10L, 63L, 64L, 100L, 1000L, 4095L, 12345L, 99999L};
        for (long val : values) {
            assertThat(ConversionUtil.decode(ConversionUtil.encode(val)))
                    .as("round-trip for %d", val)
                    .isEqualTo(val);
        }
    }

    // ========================================
    // Boundary / edge cases
    // ========================================

    @Test
    void encode_negative_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> ConversionUtil.encode(-1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("non-negative");
    }

    @Test
    void decode_invalidChar_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> ConversionUtil.decode("@#$"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid base64 character");
    }
}
