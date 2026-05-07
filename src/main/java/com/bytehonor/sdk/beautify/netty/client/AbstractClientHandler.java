package com.bytehonor.sdk.beautify.netty.client;

import com.bytehonor.sdk.beautify.netty.common.core.NettyConsumer;
import com.bytehonor.sdk.beautify.netty.common.core.NettyMessageReceiver;
import com.bytehonor.sdk.beautify.netty.common.model.NettyMessage;

/**
 * 客户端回调基类。
 * <p>
 * 默认将原始文本消息交给 NettyMessageReceiver，并支持注册按 subject 分发的消费者。
 * </p>
 *
 * @author lijianqiang
 *
 */
public abstract class AbstractClientHandler implements NettyClientHandler {

    private final NettyMessageReceiver receiver;

    public AbstractClientHandler() {
        this.receiver = new NettyMessageReceiver();
    }

    /**
     * 处理服务端消息文本，并按 NettyFrame.method 分发。
     *
     * @param stamp 通道标识
     * @param text  NettyFrame 的 JSON 文本
     */
    @Override
    public final void onMessage(String stamp, String text) {
        this.receiver.onMessage(NettyMessage.of(stamp, text));
    }

    /**
     * 注册业务消费者。
     *
     * @param consumer 按 subject 消费 payload 的消费者
     */
    public final void addConsumer(NettyConsumer consumer) {
        this.receiver.addConsumer(consumer);
    }
}
