package com.bytehonor.sdk.beautify.netty.server;

import java.util.List;
import java.util.Objects;

import com.bytehonor.sdk.beautify.netty.common.core.NettyConsumer;
import com.bytehonor.sdk.beautify.netty.common.core.NettyMessageDispatcher;

/**
 * 将 {@link NettyServerListener} 与显式注册的消费者适配为 {@link NettyServerHandler}。
 *
 * 20261224
 *
 * @author lijianqiang
 *
 */
final class NettyServerListenerAdapter implements NettyServerHandler {

    private final NettyServerListener listener;

    private final NettyMessageDispatcher dispatcher;

    NettyServerListenerAdapter(NettyServerListener listener, List<NettyConsumer> consumers) {
        this.listener = Objects.requireNonNull(listener, "listener");
        Objects.requireNonNull(consumers, "consumers");
        this.dispatcher = new NettyMessageDispatcher();
        for (NettyConsumer consumer : consumers) {
            this.dispatcher.addConsumer(consumer);
        }
    }

    @Override
    public void onStarted() {
        listener.onStarted();
    }

    @Override
    public void onFailed(Throwable error) {
        listener.onFailed(error);
    }

    @Override
    public void onMessage(String stamp, String text) {
        dispatcher.onMessage(stamp, text);
    }

    @Override
    public void onConnected(String stamp) {
        listener.onConnected(stamp);
    }

    @Override
    public void onDisconnected(String stamp) {
        listener.onDisconnected(stamp);
    }
}
