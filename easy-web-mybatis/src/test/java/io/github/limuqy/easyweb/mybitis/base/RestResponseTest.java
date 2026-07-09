package io.github.limuqy.easyweb.mybitis.base;

import io.github.limuqy.easyweb.core.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link RestResponse}.
 */
class RestResponseTest {

    @Test
    void ok_noData_returnsCode200() {
        RestResponse<Object> response = RestResponse.ok();
        assertThat(response.getCode()).isEqualTo(200);
        assertThat(response.getData()).isNull();
    }

    @Test
    void ok_withData_returnsSameData() {
        String data = "hello";
        RestResponse<String> response = RestResponse.ok(data);
        assertThat(response.getCode()).isEqualTo(200);
        assertThat(response.getData()).isEqualTo("hello");
    }

    @Test
    void fail_withMessage_setsCode500() {
        RestResponse<Object> response = RestResponse.fail("error occurred");
        assertThat(response.getCode()).isEqualTo(500);
        assertThat(response.getMessage()).isEqualTo("error occurred");
    }

    @Test
    void fail_withCodeAndMessage_setsBoth() {
        RestResponse<Object> response = RestResponse.fail(400, "bad request");
        assertThat(response.getCode()).isEqualTo(400);
        assertThat(response.getMessage()).isEqualTo("bad request");
    }

    @Test
    void checkSuccess_whenCode200_returnsTrue() {
        RestResponse<Object> response = RestResponse.ok();
        assertThat(response.checkSuccess()).isTrue();
    }

    @Test
    void checkSuccess_whenCodeNull_returnsFalse() {
        RestResponse<Object> response = new RestResponse<>();
        response.setCode(null);
        assertThat(response.checkSuccess()).isFalse();
    }

    @Test
    void checkFail_whenCode500_returnsTrue() {
        RestResponse<Object> response = RestResponse.fail("error");
        assertThat(response.checkFail()).isTrue();
    }

    @Test
    void checkFailException_whenFail_throwsBusinessException() {
        RestResponse<Object> response = RestResponse.fail("something wrong");
        assertThatThrownBy(response::checkFailException)
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("something wrong");
    }

    @Test
    void checkFailException_whenSuccess_doesNotThrow() {
        RestResponse<Object> response = RestResponse.ok();
        assertThatCode(response::checkFailException).doesNotThrowAnyException();
    }

    @Test
    void fluent_setters_chainCorrectly() {
        RestResponse<String> response = new RestResponse<String>()
                .code(201)
                .message("created")
                .data("resource");
        assertThat(response.getCode()).isEqualTo(201);
        assertThat(response.getMessage()).isEqualTo("created");
        assertThat(response.getData()).isEqualTo("resource");
    }
}
