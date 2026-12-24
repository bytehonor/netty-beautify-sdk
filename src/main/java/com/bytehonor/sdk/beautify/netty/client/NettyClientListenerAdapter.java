package com.bytehonor.sdk.beautify.netty.client;

import java.util.List;
import java.util.Objects;

import com.bytehonor.sdk.beautify.netty.common.core.NettyConsumer;
import com.bytehonor.sdk.beautify.netty.common.core.NettyMessageDispatcher;

/**
 * 将 {@link NettyClientListener} 与显式注册的消费者适配为 {@link NettyClientHandler}。
 *
 * 20261224
 *
 * @author lijianqiang
 *
 */
final class NettyClientListenerAdapter implements NettyClientHandler {

    private final NettyClientListener listener;

    private final NettyMessageDispatcher dispatcher;

    NettyClientListenerAdapter(NettyClientListener listener, List<NettyConsumer> consumers) {
        this.listener = Objects.requireNonNull(listener, "listener");
        Objects.requireNonNull(consumers, "consumers");
        this.dispatcher = new NettyMessageDispatcher();
        for (NettyConsumer consumer : consumers) {
            this.dispatcher.addConsumer(consumer);
        }
    }

    @Override
    public void onOpen(String stamp) {
        listener.onOpen(stamp);
    }

    @Override
    public void onClosed(String stamp, String msg) {
        listener.onClosed(stamp, msg);
    }

    @Override
    public void onError(String stamp, Throwable error) {
        listener.onError(stamp, error);
    }

    @Override
    public void onMessage(String stamp, String text) {
        dispatcher.onMessage(stamp, text);
    }
}
