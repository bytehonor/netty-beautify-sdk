package com.bytehonor.sdk.beautify.netty.server;

import com.bytehonor.sdk.beautify.netty.common.core.NettyConsumer;
import com.bytehonor.sdk.beautify.netty.common.core.NettyMessageDispatcher;

/**
 * 服务端回调基类。
 * <p>
 * 默认将原始文本消息交给 NettyMessageDispatcher，并支持注册按 subject 分发的消费者。
 * </p>
 *
 * @author lijianqiang
 *
 */
public abstract class AbstractServerHandler implements NettyServerHandler {

    private final NettyMessageDispatcher dispatcher;

    public AbstractServerHandler() {
        this.dispatcher = new NettyMessageDispatcher();
    }

    /**
     * 处理客户端消息文本，并按 NettyMessage.method 分发。
     *
     * @param stamp 通道标识
     * @param text  NettyMessage 的 JSON 文本
     */
    @Override
    public final void onMessage(String stamp, String text) {
        this.dispatcher.onMessage(stamp, text);
    }

    /**
     * 注册业务消费者。
     *
     * @param consumer 按 subject 消费 payload 的消费者
     */
    public final void addConsumer(NettyConsumer consumer) {
        this.dispatcher.addConsumer(consumer);
    }
}
