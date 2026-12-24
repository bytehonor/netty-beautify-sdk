package com.bytehonor.sdk.beautify.netty.common.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Netty SDK 内部安全任务基类。
 * <p>
 * run() 统一捕获异常，子类只需实现 runInSafe()。
 * </p>
 *
 * @author lijianqiang
 *
 */
public abstract class NettyTask implements Runnable {

    private static final Logger LOG = LoggerFactory.getLogger(NettyTask.class);

    @Override
    public final void run() {
        try {
            runInSafe();
        } catch (Exception e) {
            LOG.error("NettyTask error, task:{}", getClass().getSimpleName(), e);
        }
    }

    /**
     * 子类实际执行逻辑，抛出的异常会被 run() 捕获并记录。
     */
    public abstract void runInSafe();
}
