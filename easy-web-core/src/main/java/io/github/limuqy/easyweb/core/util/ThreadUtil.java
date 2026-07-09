package io.github.limuqy.easyweb.core.util;

import io.github.limuqy.easyweb.core.context.AppContext;
import io.github.limuqy.easyweb.core.thread.DefaultEasyThreadFactory;
import io.github.limuqy.easyweb.core.thread.EasyThreadFactory;
import io.github.limuqy.easyweb.model.core.UserProfile;
import org.slf4j.MDC;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.*;

/**
 * 线程工具类，统一管理异步任务执行和上下文传播。
 * <p>
 * 内部委托给 {@link EasyThreadFactory}，支持通过 {@link #setFactory(EasyThreadFactory)} 动态切换实现。
 * 默认使用 {@link DefaultEasyThreadFactory}（平台线程），Boot3 starter 提供虚拟线程实现覆盖。
 * <p>
 * {@link #wrap(Runnable)} / {@link #wrap(Callable)} 负责捕获当前线程的 MDC 和
 * AppContext.UserProfile，在任务执行时恢复，执行完成后自动清理。
 *
 * @author limuqy
 */
public class ThreadUtil extends cn.hutool.core.thread.ThreadUtil {

    private static volatile EasyThreadFactory factory;

    /**
     * 设置线程工厂（由 Spring auto-configuration 调用）。
     */
    public static void setFactory(EasyThreadFactory factory) {
        ThreadUtil.factory = factory;
    }

    private static EasyThreadFactory getFactory() {
        if (factory == null) {
            synchronized (ThreadUtil.class) {
                if (factory == null) {
                    factory = new DefaultEasyThreadFactory();
                }
            }
        }
        return factory;
    }

    // ── 异步执行（fire-and-forget，自动传播上下文）───────────

    /**
     * 异步 fire-and-forget 执行任务，自动传播 MDC 和 UserProfile 上下文。
     * <p>任务异常不会向上抛出，由线程工厂内部处理。</p>
     *
     * @param task 待执行的任务
     */
    public static void startVirtualThread(Runnable task) {
        getFactory().execute(task);
    }

    /**
     * {@link #startVirtualThread(Runnable)} 的别名，异步执行任务。
     *
     * @param task 待执行的任务
     */
    public static void startAsync(Runnable task) {
        getFactory().execute(task);
    }

    // ── 同步执行 ────────────────────────────────────────────

    /**
     * 同步执行任务，阻塞当前线程等待任务完成后返回。
     * <p>内部使用 {@link CompletableFuture#get()} 等待，任务异常会向上抛出。</p>
     *
     * @param task 待执行的任务
     * @throws RuntimeException 任务执行异常时抛出
     */
    public static void start(Runnable task) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        getFactory().execute(() -> {
            try {
                task.run();
                future.complete(null);
            } catch (Exception e) {
                future.completeExceptionally(e);
            }
        });
        try {
            future.get();
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException(e);
        }
    }

    // ── 上下文传播包装器（public，供直接操作 ExecutorService 的场景使用）───

    /**
     * 包装 Callable，使任务在任意线程执行时自动恢复当前线程的 MDC 和 UserProfile 上下文，
     * 执行完成后自动清理上下文。
     * <p>适用于手动提交到线程池的场景，确保上下文正确传播和清理。</p>
     *
     * @param <T>      返回值类型
     * @param callable 待包装的 Callable
     * @return 包装后的 Callable，自动传播和清理上下文
     */
    public static <T> Callable<T> wrap(final Callable<T> callable) {
        UserProfile userProfile = AppContext.getUserProfile();
        Map<String, String> contextMap = MDC.getCopyOfContextMap();
        return () -> {
            DefaultEasyThreadFactory.restoreContext(contextMap, userProfile);
            try {
                return callable.call();
            } finally {
                DefaultEasyThreadFactory.clearContext();
            }
        };
    }

    /**
     * 包装 Runnable，使任务在任意线程执行时自动恢复当前线程的 MDC 和 UserProfile 上下文，
     * 执行完成后自动清理上下文。
     * <p>适用于手动提交到线程池的场景，确保上下文正确传播和清理。</p>
     *
     * @param runnable 待包装的 Runnable
     * @return 包装后的 Runnable，自动传播和清理上下文
     */
    public static Runnable wrap(final Runnable runnable) {
        UserProfile userProfile = AppContext.getUserProfile();
        Map<String, String> contextMap = MDC.getCopyOfContextMap();
        return () -> {
            DefaultEasyThreadFactory.restoreContext(contextMap, userProfile);
            try {
                runnable.run();
            } finally {
                DefaultEasyThreadFactory.clearContext();
            }
        };
    }

    // ── 线程池创建（返回自动传播上下文的 ExecutorService）───

    /**
     * 创建自动传播上下文的线程池，核心线程数 = CPU 核数，最大队列 = {@link Short#MAX_VALUE}。
     *
     * @return 上下文感知的 ExecutorService
     */
    public static ExecutorService virtualExecutor() {
        return new ContextAwareExecutorService(
                getFactory().newExecutorService(Runtime.getRuntime().availableProcessors(), Short.MAX_VALUE));
    }

    /**
     * 创建指定参数的上下文感知线程池。
     *
     * @param corePoolSize 核心线程数
     * @param maxQueue     最大队列长度
     * @return 上下文感知的 ExecutorService
     */
    public static ExecutorService blockingVirtualService(int corePoolSize, int maxQueue) {
        return new ContextAwareExecutorService(
                getFactory().newExecutorService(corePoolSize, maxQueue));
    }

    /**
     * 创建指定核心线程数、默认最大队列 {@link Short#MAX_VALUE} 的上下文感知线程池。
     *
     * @param corePoolSize 核心线程数
     * @return 上下文感知的 ExecutorService
     */
    public static ExecutorService blockingVirtualService(int corePoolSize) {
        return new ContextAwareExecutorService(
                getFactory().newExecutorService(corePoolSize, Short.MAX_VALUE));
    }

    /**
     * 创建默认参数（核心线程数 = CPU 核数，最大队列 = {@link Short#MAX_VALUE}）的上下文感知线程池。
     *
     * @return 上下文感知的 ExecutorService
     */
    public static ExecutorService blockingVirtualService() {
        return new ContextAwareExecutorService(
                getFactory().newExecutorService(Runtime.getRuntime().availableProcessors(), Short.MAX_VALUE));
    }

    // ── 自动包装上下文的 ExecutorService 装饰器 ─────────────

    private static class ContextAwareExecutorService extends AbstractExecutorService {

        private final ExecutorService delegate;

        ContextAwareExecutorService(ExecutorService delegate) {
            this.delegate = delegate;
        }

        @Override
        public void shutdown() {
            delegate.shutdown();
        }

        @Override
        public List<Runnable> shutdownNow() {
            return delegate.shutdownNow();
        }

        @Override
        public boolean isShutdown() {
            return delegate.isShutdown();
        }

        @Override
        public boolean isTerminated() {
            return delegate.isTerminated();
        }

        @Override
        public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
            return delegate.awaitTermination(timeout, unit);
        }

        @Override
        public void execute(Runnable command) {
            delegate.execute(wrap(command));
        }

        @Override
        public Future<?> submit(Runnable task) {
            return delegate.submit(wrap(task));
        }

        @Override
        public <T> Future<T> submit(Runnable task, T result) {
            return delegate.submit(wrap(task), result);
        }

        @Override
        public <T> Future<T> submit(Callable<T> task) {
            return delegate.submit(wrap(task));
        }
    }

    // ── 线程池关闭 ──────────────────────────────────────────

    /**
     * 优雅关闭线程池，默认 2 小时超时。
     *
     * @param executorService 待关闭的线程池
     */
    public static void closeExecutor(ExecutorService executorService) {
        closeExecutor(executorService, 2L, TimeUnit.HOURS);
    }

    /**
     * 优雅关闭线程池，自定义超时时间。
     * <p>关闭失败时调用 {@code shutdownNow()} 强制终止。</p>
     *
     * @param executorService 待关闭的线程池
     * @param timeout         等待超时时间
     * @param unit            超时时间单位
     */
    public static void closeExecutor(ExecutorService executorService, Long timeout, TimeUnit unit) {
        if (Objects.isNull(executorService)) {
            return;
        }
        boolean terminated = executorService.isTerminated();
        if (!terminated) {
            executorService.shutdown();
            boolean interrupted = false;
            while (!terminated) {
                try {
                    terminated = executorService.awaitTermination(timeout, unit);
                } catch (InterruptedException e) {
                    if (!interrupted) {
                        executorService.shutdownNow();
                        interrupted = true;
                    }
                }
            }
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
