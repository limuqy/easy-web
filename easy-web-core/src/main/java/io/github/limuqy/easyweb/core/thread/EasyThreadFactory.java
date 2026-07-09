package io.github.limuqy.easyweb.core.thread;

import java.util.concurrent.ExecutorService;

/**
 * 线程工厂接口，统一管理异步任务的上下文传播和线程池创建。
 * <p>
 * 默认实现使用平台线程，Spring Boot 3 starter 提供虚拟线程实现覆盖。
 * 所有异步任务通过此接口执行时，会自动传播 MDC 上下文和 AppContext。
 *
 * @author limuqy
 */
public interface EasyThreadFactory {

    /**
     * 异步执行任务，内部自动完成 MDC 和 AppContext 上下文的传播与清理。
     *
     * @param task 待执行任务
     */
    void execute(Runnable task);

    /**
     * 创建线程池，提交到该线程池的任务会自动完成上下文传播。
     *
     * @param corePoolSize 核心线程数
     * @param maxQueue     最大队列长度
     * @return ExecutorService
     */
    ExecutorService newExecutorService(int corePoolSize, int maxQueue);

}
