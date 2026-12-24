package com.bytehonor.sdk.beautify.netty.common.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 线程休眠工具。
 * <p>
 * 统一处理中断状态，主要用于示例和测试等待。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettySleeper {

    private static final Logger LOG = LoggerFactory.getLogger(NettySleeper.class);

    /**
     * 休眠指定毫秒数，millis 小于 1 时直接返回。
     *
     * @param millis 休眠时长，单位：毫秒
     */
    public static void sleep(long millis) {
        if (millis < 1L) {
            return;
        }
        LOG.debug("sleep millis:{}", millis);
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.warn("sleep interrupted, millis:{}", millis);
        }
    }
}
