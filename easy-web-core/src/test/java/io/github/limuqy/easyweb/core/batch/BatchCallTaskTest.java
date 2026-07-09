package io.github.limuqy.easyweb.core.batch;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.Callable;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for {@link BatchCallTask} builder and execution.
 */
class BatchCallTaskTest {

    @Test
    void builder_createsNonNull() {
        assertThat(BatchCallTask.<String>builder()).isNotNull();
    }

    @Test
    void builder_withParallel_createsNonNull() {
        assertThat(BatchCallTask.<Integer>builder(2)).isNotNull();
    }

    @Test
    void singleTask_returnsResult() {
        Callable<String> task = () -> "hello";
        List<String> results = BatchCallTask.<String>builder()
                .parallel(1)
                .task(task)
                .run();
        assertThat(results).containsExactly("hello");
    }

    @Test
    void multipleTasks_returnAllResults() {
        List<Integer> results = BatchCallTask.<Integer>builder()
                .parallel(4)
                .task(() -> 1)
                .task(() -> 2)
                .task(() -> 3)
                .run();
        assertThat(results).containsExactlyInAnyOrder(1, 2, 3);
    }

    @Test
    void noTask_runReturnsEmptyList() {
        List<Object> results = BatchCallTask.builder().run();
        assertThat(results).isEmpty();
    }

    @Test
    void timeoutConfig_setMinutesUnit() {
        BatchCallTask<String> callTask = BatchCallTask.<String>builder().timeout(15);
        assertThat(callTask).isNotNull();
    }

}
