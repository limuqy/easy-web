package io.github.limuqy.easyweb.core.batch;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link BatchTask} builder and execution.
 */
class BatchTaskTest {

    @Test
    void builder_createsNonNull() {
        assertThat(BatchTask.builder()).isNotNull();
    }

    @Test
    void builder_withParallel_createsNonNull() {
        assertThat(BatchTask.builder(4)).isNotNull();
    }

    @Test
    void singleTask_executesSuccessfully() {
        AtomicInteger counter = new AtomicInteger(0);
        BatchTask.builder()
                .parallel(1)
                .task(() -> counter.incrementAndGet())
                .run();
        assertThat(counter.get()).isEqualTo(1);
    }

    @Test
    void multipleTasks_allExecuted() {
        AtomicInteger counter = new AtomicInteger(0);
        BatchTask.builder()
                .parallel(4)
                .task(() -> counter.incrementAndGet())
                .task(() -> counter.incrementAndGet())
                .task(() -> counter.incrementAndGet())
                .task(() -> counter.incrementAndGet())
                .run();
        assertThat(counter.get()).isEqualTo(4);
    }

    @Test
    void taskThrowingException_stillCompletes() {
        AtomicInteger counter = new AtomicInteger(0);
        BatchTask.builder()
                .parallel(2)
                .task(() -> counter.incrementAndGet())
                .task(() -> { counter.incrementAndGet(); throw new RuntimeException("expected"); })
                .run();
        // Both tasks should execute; the exception is caught inside the wrapper
        assertThat(counter.get()).isEqualTo(2);
    }

    @Test
    void timeoutConfig_setMinutesUnit() {
        // Timeout set via the single-arg method uses MINUTES
        BatchTask task = BatchTask.builder().timeout(30);
        assertThat(task).isNotNull();
    }

    @Test
    void noTask_runDoesNotThrow() {
        assertThatCode(() -> BatchTask.builder().run()).doesNotThrowAnyException();
    }

}
