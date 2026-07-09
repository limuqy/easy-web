package io.github.limuqy.easyweb.core.thread;

import io.github.limuqy.easyweb.core.context.AppContext;
import io.github.limuqy.easyweb.core.queue.PutBlockingQueue;
import io.github.limuqy.easyweb.model.core.UserProfile;
import org.slf4j.MDC;

import java.util.Map;
import java.util.concurrent.*;
import java.util.function.Supplier;

/**
 * 默认线程工厂，使用平台线程 + 有界阻塞队列。
 * <p>
 * {@link #wrap(Runnable)} 和 {@link #wrap(Callable)} 负责捕获当前线程的
 * MDC 上下文和 AppContext.UserProfile，并在任务执行时恢复，执行后清理。
 *
 * @author limuqy
 */
public class DefaultEasyThreadFactory implements EasyThreadFactory {

    private final ExecutorService sharedExecutor;

    public DefaultEasyThreadFactory() {
        this(Runtime.getRuntime().availableProcessors(), Short.MAX_VALUE);
    }

    public DefaultEasyThreadFactory(int corePoolSize, int maxQueue) {
        this.sharedExecutor = new ThreadPoolExecutor(
                corePoolSize, corePoolSize,
                5L, TimeUnit.MINUTES,
                new PutBlockingQueue<>(maxQueue));
    }

    @Override
    public void execute(Runnable task) {
        sharedExecutor.execute(wrap(task));
    }

    @Override
    public ExecutorService newExecutorService(int corePoolSize, int maxQueue) {
        return new ThreadPoolExecutor(
                corePoolSize, corePoolSize,
                5L, TimeUnit.MINUTES,
                new PutBlockingQueue<>(maxQueue));
    }

    // ── 上下文传播 ──────────────────────────────────────────

    public Runnable wrap(final Runnable task) {
        UserProfile userProfile = AppContext.getUserProfile();
        Map<String, String> contextMap = MDC.getCopyOfContextMap();
        return () -> {
            restoreContext(contextMap, userProfile);
            try {
                task.run();
            } finally {
                clearContext();
            }
        };
    }

    public <T> Callable<T> wrap(final Callable<T> task) {
        UserProfile userProfile = AppContext.getUserProfile();
        Map<String, String> contextMap = MDC.getCopyOfContextMap();
        return () -> {
            restoreContext(contextMap, userProfile);
            try {
                return task.call();
            } finally {
                clearContext();
            }
        };
    }

    // ── 上下文管理工具方法 ─────────────────────────────────

    public static void restoreContext(Map<String, String> contextMap, UserProfile userProfile) {
        if (contextMap != null && !contextMap.isEmpty()) {
            MDC.setContextMap(contextMap);
        }
        AppContext.setUserProfile(userProfile);
    }

    public static void clearContext() {
        MDC.clear();
        AppContext.clear();
    }

}
