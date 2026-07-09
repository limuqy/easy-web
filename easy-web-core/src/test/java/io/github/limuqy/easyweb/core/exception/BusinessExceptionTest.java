package io.github.limuqy.easyweb.core.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link BusinessException}.
 */
class BusinessExceptionTest {

    @Test
    void constructor_simpleMessage_setsMessage() {
        BusinessException ex = new BusinessException("something went wrong");
        assertThat(ex.getMessage()).isEqualTo("something went wrong");
    }

    @Test
    void constructor_formatWithParams_formatsCorrectly() {
        BusinessException ex = new BusinessException("code=%d, name=%s", 400, "Bad Request");
        assertThat(ex.getMessage()).isEqualTo("code=400, name=Bad Request");
    }

    @Test
    void constructor_singleParam_formatsCorrectly() {
        BusinessException ex = new BusinessException("user %s not found", "E001");
        assertThat(ex.getMessage()).isEqualTo("user E001 not found");
    }

    @Test
    void constructor_withCause_setsCauseAndMessage() {
        IllegalArgumentException cause = new IllegalArgumentException("root cause");
        BusinessException ex = new BusinessException(cause, "wrapper: %s", "test");

        assertThat(ex.getCause()).isSameAs(cause);
        assertThat(ex.getMessage()).isEqualTo("wrapper: test");
    }

    @Test
    void constructor_causeOnly_setsCause() {
        RuntimeException cause = new RuntimeException("root");
        BusinessException ex = new BusinessException(cause);

        assertThat(ex.getCause()).isSameAs(cause);
    }

    @Test
    void constructor_isRuntimeException() {
        BusinessException ex = new BusinessException("test");
        assertThat(ex).isInstanceOf(RuntimeException.class);
    }

    @Test
    void constructor_noParams_throwsMissingFormatException() {
        // String.format throws MissingFormatArgumentException when format specifiers
        // have no corresponding arguments
        assertThatThrownBy(() -> new BusinessException("user %s not found"))
                .isInstanceOf(java.util.MissingFormatArgumentException.class);
    }
}
