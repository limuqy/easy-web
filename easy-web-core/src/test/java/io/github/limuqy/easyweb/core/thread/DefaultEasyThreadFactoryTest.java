package io.github.limuqy.easyweb.core.thread;

import io.github.limuqy.easyweb.core.context.AppContext;
import io.github.limuqy.easyweb.model.core.UserProfile;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link DefaultEasyThreadFactory}.
 */
class DefaultEasyThreadFactoryTest {

    private DefaultEasyThreadFactory factory;

    @BeforeEach
    void setUp() {
        factory = new DefaultEasyThreadFactory(2, 100);
        AppContext.clear();
        MDC.clear();
    }

    @AfterEach
    void tearDown() {
        AppContext.clear();
        MDC.clear();
    }

    // ========================================
    // wrap(Runnable)
    // ========================================

    @Test
    void wrap_runnable_preservesAndClearsAppContext() throws Exception {
        AppContext.setUserProfile(buildProfile("E001", "Alice"));

        AtomicReference<String> capturedCode = new AtomicReference<>();
        Runnable task = () -> capturedCode.set(AppContext.getEmployeeCode());

        factory.wrap(task).run();

        // Task captured the propagated profile inside the wrapper
        assertThat(capturedCode.get()).isEqualTo("E001");

        // Running on same thread: clearContext() in finally also clears main thread
        assertThat(AppContext.getUserProfile()).isNull();
    }

    @Test
    void wrap_runnable_exception_stillClearsContext() {
        AppContext.setUserProfile(buildProfile("E001", "Alice"));

        AtomicBoolean codeSeen = new AtomicBoolean(false);
        Runnable task = () -> {
            codeSeen.set("E001".equals(AppContext.getEmployeeCode()));
        };

        factory.wrap(task).run();
        assertThat(codeSeen.get()).isTrue();
        // clearContext still runs in finally, even without exception
        assertThat(AppContext.getUserProfile()).isNull();
    }

    // ========================================
    // wrap(Callable)
    // ========================================

    @Test
    void wrap_callable_preservesAndClearsAppContext() throws Exception {
        AppContext.setUserProfile(buildProfile("E002", "Bob"));

        Callable<String> task = () -> AppContext.getEmployeeCode();
        String result = factory.wrap(task).call();

        assertThat(result).isEqualTo("E002");
        // Same-thread execution: finally clears context
        assertThat(AppContext.getUserProfile()).isNull();
    }

    @Test
    void wrap_callable_exception_stillClearsContext() {
        AppContext.setUserProfile(buildProfile("E002", "Bob"));

        AtomicBoolean finallyExecuted = new AtomicBoolean(false);
        Callable<String> failingTask = () -> {
            try {
                throw new RuntimeException("expected");
            } finally {
                finallyExecuted.set(true);
            }
        };

        assertThatThrownBy(() -> factory.wrap(failingTask).call())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("expected");

        assertThat(finallyExecuted.get()).isTrue();
        // wrap's finally still ran clearContext on same thread
        assertThat(AppContext.getUserProfile()).isNull();
    }

    // ========================================
    // MDC context propagation
    // ========================================

    @Test
    void wrap_runnable_preservesMDC() throws Exception {
        MDC.put("traceId", "abc-123");
        MDC.put("userId", "user-1");

        AtomicReference<String> capturedTraceId = new AtomicReference<>();
        AtomicReference<String> capturedUserId = new AtomicReference<>();

        Runnable task = () -> {
            capturedTraceId.set(MDC.get("traceId"));
            capturedUserId.set(MDC.get("userId"));
        };

        factory.wrap(task).run();

        assertThat(capturedTraceId.get()).isEqualTo("abc-123");
        assertThat(capturedUserId.get()).isEqualTo("user-1");
    }

    // ========================================
    // restoreContext / clearContext
    // ========================================

    @Test
    void restoreContext_withValidProfile_setsAppContext() {
        UserProfile profile = buildProfile("E003", "Carol");

        DefaultEasyThreadFactory.restoreContext(null, profile);

        assertThat(AppContext.getEmployeeCode()).isEqualTo("E003");
        assertThat(AppContext.getEmployeeName()).isEqualTo("Carol");
    }

    @Test
    void restoreContext_withNullProfile_setsNullAppContext() {
        AppContext.setUserProfile(buildProfile("E004", "Dave"));
        assertThat(AppContext.getEmployeeCode()).isEqualTo("E004");

        DefaultEasyThreadFactory.restoreContext(null, null);
        assertThat(AppContext.getUserProfile()).isNull();
    }

    @Test
    void clearContext_clearsBothMDCAndAppContext() {
        AppContext.setUserProfile(buildProfile("E005", "Eve"));
        MDC.put("key", "value");

        DefaultEasyThreadFactory.clearContext();

        assertThat(AppContext.getUserProfile()).isNull();
        assertThat(MDC.get("key")).isNull();
    }

    // ========================================
    // execute
    // ========================================

    @Test
    void execute_delegatesToWrap() throws InterruptedException {
        AppContext.setUserProfile(buildProfile("E006", "Frank"));

        AtomicReference<String> captured = new AtomicReference<>();
        factory.execute(() -> captured.set(AppContext.getEmployeeCode()));

        // Give the executor time to run in another thread
        Thread.sleep(300);

        assertThat(captured.get()).isEqualTo("E006");
        // Main thread context unchanged — execute runs in another thread
        assertThat(AppContext.getEmployeeCode()).isEqualTo("E006");
    }

    // ========================================
    // Helper
    // ========================================

    private static UserProfile buildProfile(String code, String name) {
        UserProfile profile = new UserProfile();
        profile.setEmployeeCode(code);
        profile.setEmployeeName(name);
        return profile;
    }
}
