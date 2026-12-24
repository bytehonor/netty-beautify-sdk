package com.bytehonor.sdk.beautify.netty.common.task;

import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.springframework.scheduling.concurrent.CustomizableThreadFactory;

/**
 * Netty SDK 内部定时任务调度器。
 * <p>
 * 使用单线程 ScheduledExecutorService 执行固定间隔任务，线程为 daemon 避免阻塞应用退出。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyTaskScheduler {

    private static final String NAMED = "netty-schedule-thread-";

    private final ScheduledExecutorService service;

    private NettyTaskScheduler() {
        CustomizableThreadFactory factory = new CustomizableThreadFactory(NAMED);
        factory.setDaemon(true);
        this.service = Executors.newScheduledThreadPool(1, factory);
    }

    private static class LazyHolder {
        private static final NettyTaskScheduler SINGLE = new NettyTaskScheduler();
    }

    private static NettyTaskScheduler self() {
        return LazyHolder.SINGLE;
    }

    private ScheduledFuture<?> scheduleAtFixedRate(NettyTask task, long delayMillis, long intervalMillis) {
        return service.scheduleAtFixedRate(task, delayMillis, intervalMillis, TimeUnit.MILLISECONDS);
    }

    /**
     * 按固定间隔调度任务，时间单位为毫秒。
     *
     * @param task           待执行任务
     * @param delayMillis    首次执行延迟
     * @param intervalMillis 后续执行间隔
     * @return 可取消的调度句柄
     */
    public static ScheduledFuture<?> schedule(NettyTask task, long delayMillis, long intervalMillis) {
        Objects.requireNonNull(task, "task");
        if (delayMillis < 0 || intervalMillis < 1) {
            throw new IllegalArgumentException("invalid schedule delay:" + delayMillis + ", interval:" + intervalMillis);
        }
        return self().scheduleAtFixedRate(task, delayMillis, intervalMillis);
    }

    /**
     * 关闭全局调度线程池。
     */
    public static void shutdown() {
        self().service.shutdownNow();
    }
}
