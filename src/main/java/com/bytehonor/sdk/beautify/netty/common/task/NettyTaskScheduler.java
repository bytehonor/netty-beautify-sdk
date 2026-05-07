package com.bytehonor.sdk.beautify.netty.common.task;

import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.scheduling.concurrent.CustomizableThreadFactory;

/**
 * Netty SDK 内部定时任务调度器。
 * <p>
 * 使用单线程 ScheduledExecutorService 执行固定间隔任务。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyTaskScheduler {

    private static final String NAMED = "netty-schedule-thread-";

    private final ScheduledExecutorService service;

    private NettyTaskScheduler() {
        this.service = Executors.newScheduledThreadPool(1, new CustomizableThreadFactory(NAMED));
    }

    private static class LazyHolder {
        private static NettyTaskScheduler SINGLE = new NettyTaskScheduler();
    }

    private static NettyTaskScheduler self() {
        return LazyHolder.SINGLE;
    }

    private void scheduleAtFixedRate(NettyTask task, long delayMillis, long intervalMillis) {
        // 第二个参数为首次执行的延时时间，第三个参数为定时执行的间隔时间
        service.scheduleAtFixedRate(task, delayMillis, intervalMillis, TimeUnit.MILLISECONDS);
    }

    /**
     * 按固定间隔调度任务，时间单位为毫秒。
     * 
     * @param task           待执行任务
     * @param delayMillis    首次执行延迟
     * @param intervalMillis 后续执行间隔
     */
    public static void schedule(NettyTask task, long delayMillis, long intervalMillis) {
        Objects.requireNonNull(task, "task");

        self().scheduleAtFixedRate(task, delayMillis, intervalMillis);
    }
}
