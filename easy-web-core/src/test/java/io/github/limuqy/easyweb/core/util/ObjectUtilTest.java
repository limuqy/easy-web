package io.github.limuqy.easyweb.core.util;

import io.github.limuqy.easyweb.core.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link ObjectUtil}.
 */
class ObjectUtilTest {

    // ========================================
    // isEmpty(Object, String)
    // ========================================

    @Test
    void isEmpty_nullObject_throwsBusinessException() {
        assertThatThrownBy(() -> ObjectUtil.isEmpty(null, "param must not be null"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("param must not be null");
    }

    @Test
    void isEmpty_emptyString_throwsBusinessException() {
        // Hutool ObjectUtil.isEmpty("") returns true
        assertThatThrownBy(() -> ObjectUtil.isEmpty("", "name is required"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("name is required");
    }

    @Test
    void isEmpty_nonEmptyObject_doesNotThrow() {
        assertThatCode(() -> ObjectUtil.isEmpty("hello", "should not throw"))
                .doesNotThrowAnyException();
    }

    @Test
    void isEmpty_nonNullObject_doesNotThrow() {
        assertThatCode(() -> ObjectUtil.isEmpty(123, "should not throw"))
                .doesNotThrowAnyException();
    }

    // ========================================
    // getNotEmpty
    // ========================================

    @Test
    void getNotEmpty_firstNonNull_returnsFirst() {
        String result = ObjectUtil.getNotEmpty("a", "b");
        assertThat(result).isEqualTo("a");
    }

    @Test
    void getNotEmpty_firstNull_returnsSecond() {
        String result = ObjectUtil.getNotEmpty(null, "b");
        assertThat(result).isEqualTo("b");
    }

    @Test
    void getNotEmpty_allNull_returnsNull() {
        assertThat(ObjectUtil.<String>getNotEmpty(null, null)).isNull();
    }

    @Test
    void getNotEmpty_emptyParameter_returnsNull() {
        Object result = ObjectUtil.getNotEmpty();
        assertThat(result).isNull();
    }

    @Test
    void getNotEmpty_emptyString_returnsEmptyString() {
        // String uses isNotNull (not isNotEmpty), so "" is treated as "not null"
        String result = ObjectUtil.getNotEmpty("", "fallback");
        assertThat(result).isEmpty();
    }

    @Test
    void getNotEmpty_nullString_returnsNext() {
        // null String: isNotNull returns false, falls through to isNotEmpty which also fails
        String result = ObjectUtil.getNotEmpty(null, "fallback");
        assertThat(result).isEqualTo("fallback");
    }

    // ========================================
    // getNotEmptyElse
    // ========================================

    @Test
    void getNotEmptyElse_firstNonNull_returnsFirst() {
        String result = ObjectUtil.getNotEmptyElse("a", "b");
        assertThat(result).isEqualTo("a");
    }

    @Test
    void getNotEmptyElse_allNull_throwsNullPointerException() {
        assertThatThrownBy(() -> ObjectUtil.<String>getNotEmptyElse(null, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void getNotEmptyElse_allEmptyStrings_returnsEmptyString() {
        // "" passes isNotNull check for String
        String result = ObjectUtil.getNotEmptyElse("", "");
        assertThat(result).isEmpty();
    }
}
