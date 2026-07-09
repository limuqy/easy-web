package io.github.limuqy.easyweb.core.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link LambdaUtil}.
 */
class LambdaUtilTest {

    // ========================================
    // methodToProperty
    // ========================================

    @Test
    void methodToProperty_getPrefix_returnsCamelCase() {
        assertThat(LambdaUtil.methodToProperty("getName")).isEqualTo("name");
        assertThat(LambdaUtil.methodToProperty("getUserName")).isEqualTo("userName");
    }

    @Test
    void methodToProperty_setPrefix_returnsCamelCase() {
        assertThat(LambdaUtil.methodToProperty("setName")).isEqualTo("name");
        assertThat(LambdaUtil.methodToProperty("setUserName")).isEqualTo("userName");
    }

    @Test
    void methodToProperty_isPrefix_returnsCamelCase() {
        assertThat(LambdaUtil.methodToProperty("isActive")).isEqualTo("active");
        assertThat(LambdaUtil.methodToProperty("isDeleted")).isEqualTo("deleted");
    }

    @Test
    void methodToProperty_invalidPrefix_throwsRuntimeException() {
        assertThatThrownBy(() -> LambdaUtil.methodToProperty("fooBar"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Error parsing property name");
    }

    @Test
    void methodToProperty_emptyString_throwsRuntimeException() {
        assertThatThrownBy(() -> LambdaUtil.methodToProperty(""))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Error parsing property name");
    }

    @Test
    void methodToProperty_singleChar_is_returnsEmpty() {
        // "is" prefix: substring(2) = "" → getFirstLowerCaseString("") = ""
        assertThat(LambdaUtil.methodToProperty("is")).isEmpty();
    }

    // ========================================
    // getFieldName
    // ========================================

    @Test
    void getFieldName_null_returnsNull() {
        // Cast to resolve ambiguity with parent class overloads
        assertThat(LambdaUtil.getFieldName((Object) null)).isNull();
    }

    @Test
    void getFieldName_plainObject_returnsNull() {
        // A plain String is neither a Proxy nor has writeReplace
        assertThat(LambdaUtil.getFieldName("notALambda")).isNull();
    }
}
