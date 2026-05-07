package com.bytehonor.sdk.beautify.netty.common.task;

import com.bytehonor.sdk.beautify.netty.common.core.NettyMessageSender;
import com.bytehonor.sdk.beautify.netty.common.model.NettyPayload;

/**
 * 单条业务载荷发送任务。
 * <p>
 * 由 NettyMessageSender 的单线程发送队列执行。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettySendTask extends NettyTask {

    private final String stamp;

    private final NettyPayload payload;

    public NettySendTask(String stamp, NettyPayload payload) {
        this.stamp = stamp;
        this.payload = payload;
    }

    /**
     * 创建发送任务。
     *
     * @param stamp   通道标识
     * @param payload 业务载荷
     * @return 发送任务
     */
    public static NettySendTask of(String stamp, NettyPayload payload) {
        return new NettySendTask(stamp, payload);
    }

    @Override
    public void runInSafe() {
        NettyMessageSender.send(stamp, payload);
    }

}
