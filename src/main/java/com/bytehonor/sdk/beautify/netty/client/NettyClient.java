package com.bytehonor.sdk.beautify.netty.client;

import java.util.Objects;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.beautify.netty.common.cache.ChannelCacheHolder;
import com.bytehonor.sdk.beautify.netty.common.cache.StampChannelHolder;
import com.bytehonor.sdk.beautify.netty.common.core.NettyMessageSender;
import com.bytehonor.sdk.beautify.netty.common.model.NettyClientConfig;
import com.bytehonor.sdk.beautify.netty.common.task.NettyTask;
import com.bytehonor.sdk.beautify.netty.common.task.NettyTaskScheduler;
import com.bytehonor.sdk.beautify.netty.common.util.NettyChannelUtils;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioSocketChannel;

/**
 * Netty 客户端入口。
 * <p>
 * 负责创建 Bootstrap、连接服务端，并通过定时 ping 保持连接可用；支持优雅关闭。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyClient implements AutoCloseable {

    private static final Logger LOG = LoggerFactory.getLogger(NettyClient.class);

    private final String stamp;
    private final NettyClientConfig config;
    private final NettyClientHandler handler;
    private final EventLoopGroup eventLoopGroup;
    private final Bootstrap bootstrap;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean connecting = new AtomicBoolean(false);
    private final AtomicBoolean closed = new AtomicBoolean(false);

    private volatile ScheduledFuture<?> keepAliveFuture;

    // 根据 host:port 生成固定 stamp，用于客户端连接缓存和后续发送消息。
    private NettyClient(NettyClientConfig config, NettyClientHandler handler) {
        this.stamp = NettyChannelUtils.stamp(config.getHost(), config.getPort());
        this.config = config;
        this.handler = handler;
        this.eventLoopGroup = new MultiThreadIoEventLoopGroup(config.getClientThreads(), NioIoHandler.newFactory());
        this.bootstrap = makeBootstrap();
    }

    private Bootstrap makeBootstrap() {
        Bootstrap bootstrap = new Bootstrap();
        bootstrap.group(eventLoopGroup).channel(NioSocketChannel.class);
        bootstrap.handler(new NettyClientInitializer(stamp, config, handler));
        bootstrap.option(ChannelOption.CONNECT_TIMEOUT_MILLIS, config.getConnectTimeoutMillis());
        bootstrap.option(ChannelOption.SO_KEEPALIVE, true);
        bootstrap.option(ChannelOption.TCP_NODELAY, true);
        return bootstrap;
    }

    /**
     * 启动客户端连接，并开启定时 ping 保活。重复调用不会创建重复的心跳任务。
     */
    public void run() {
        if (closed.get()) {
            LOG.warn("Netty client already closed, stamp:{}", stamp);
            return;
        }
        if (running.compareAndSet(false, true) == false) {
            LOG.warn("Netty client already running, stamp:{}", stamp);
            return;
        }
        connect();
        keepAlive();
    }

    /**
     * 异步发起连接请求，连接失败时回调 handler.onError，避免阻塞调度线程。
     * 同一时刻只允许一次连接尝试。
     */
    public void connect() {
        if (closed.get()) {
            return;
        }
        if (isConnected()) {
            return;
        }
        if (connecting.compareAndSet(false, true) == false) {
            LOG.debug("Netty client connecting, stamp:{}", stamp);
            return;
        }
        LOG.info("Netty client connect, stamp:{}", stamp);
        try {
            ChannelFuture future = bootstrap.connect(config.getHost(), config.getPort());
            future.addListener((ChannelFutureListener) f -> {
                connecting.set(false);
                if (f.isSuccess()) {
                    LOG.info("Netty client connect success, stamp:{}", stamp);
                } else {
                    Throwable cause = f.cause();
                    LOG.error("Netty client connect failed, stamp:{}, cause:{}", stamp,
                            cause == null ? "unknown" : cause.getMessage(), cause);
                    notifyError(cause);
                }
            });
        } catch (Exception e) {
            connecting.set(false);
            LOG.error("Netty client connect failed, stamp:{}, error", stamp, e);
            notifyError(e);
        }
    }

    private void keepAlive() {
        keepAliveFuture = NettyTaskScheduler.schedule(new NettyTask() {
            @Override
            public void runInSafe() {
                if (closed.get()) {
                    return;
                }
                try {
                    if (isConnected()) {
                        ping();
                    } else {
                        connect();
                    }
                } catch (Exception e) {
                    LOG.warn("ping error, try reconnect, stamp:{}, error:{}", stamp, e.getMessage());
                    connect();
                }
            }
        }, config.getPingDelayMillis(), config.getPingIntervalMillis());
    }

    private void notifyError(Throwable cause) {
        try {
            handler.onError(stamp, cause);
        } catch (Exception e) {
            LOG.error("handler onError failed, stamp:{}", stamp, e);
        }
    }

    /**
     * 返回客户端连接使用的通道标识。
     *
     * @return 通道标识
     */
    public String getStamp() {
        return stamp;
    }

    /**
     * 判断当前 stamp 是否已绑定可用通道。
     *
     * @return true 表示连接存在且 channel 处于 active 状态
     */
    public boolean isConnected() {
        if (closed.get()) {
            return false;
        }
        Channel channel = StampChannelHolder.get(stamp);
        return channel != null && channel.isActive();
    }

    private void ping() {
        NettyMessageSender.ping(stamp);
    }

    /**
     * 关闭客户端连接、取消心跳任务并释放 EventLoopGroup。
     */
    @Override
    public void close() {
        if (closed.compareAndSet(false, true) == false) {
            return;
        }
        running.set(false);
        ScheduledFuture<?> future = keepAliveFuture;
        if (future != null) {
            future.cancel(false);
        }
        Channel channel = StampChannelHolder.get(stamp);
        if (channel != null) {
            channel.close();
            StampChannelHolder.remove(stamp, channel);
            ChannelCacheHolder.remove(channel);
        }
        eventLoopGroup.shutdownGracefully();
        LOG.info("Netty client closed, stamp:{}", stamp);
    }

    public static final Builder builder(String host, int port) {
        return new Builder(host, port);
    }

    /**
     * NettyClient 构建器。
     *
     * @author lijianqiang
     */
    public static final class Builder {
        private final NettyClientConfig config;
        private NettyClientHandler handler;

        private Builder(String host, int port) {
            this.config = NettyClientConfig.of(host, port);
            this.handler = new DefaultNettyClientHandler();
        }

        /**
         * 设置客户端事件回调。
         *
         * @param handler 客户端回调处理器
         * @return 当前构建器
         */
        public Builder handler(NettyClientHandler handler) {
            this.handler = Objects.requireNonNull(handler, "handler");
            return this;
        }

        /**
         * 设置连接超时时间。
         *
         * @param connectTimeoutMillis 超时毫秒数
         * @return 当前构建器
         */
        public Builder connectTimeoutMillis(int connectTimeoutMillis) {
            this.config.setConnectTimeoutMillis(connectTimeoutMillis);
            return this;
        }

        /**
         * 设置心跳首次延迟与间隔。
         *
         * @param delayMillis    首次延迟毫秒数
         * @param intervalMillis 周期间隔毫秒数
         * @return 当前构建器
         */
        public Builder ping(long delayMillis, long intervalMillis) {
            this.config.setPingDelayMillis(delayMillis);
            this.config.setPingIntervalMillis(intervalMillis);
            return this;
        }

        /**
         * 设置连接空闲检测时间。
         *
         * @param readIdleSeconds  读空闲秒数
         * @param writeIdleSeconds 写空闲秒数
         * @param allIdleSeconds   读写均空闲秒数
         * @return 当前构建器
         */
        public Builder idles(int readIdleSeconds, int writeIdleSeconds, int allIdleSeconds) {
            this.config.setReadIdleSeconds(readIdleSeconds);
            this.config.setWriteIdleSeconds(writeIdleSeconds);
            this.config.setAllIdleSeconds(allIdleSeconds);
            return this;
        }

        /**
         * 设置客户端 EventLoop 线程数。
         *
         * @param clientThreads 线程数
         * @return 当前构建器
         */
        public Builder clientThreads(int clientThreads) {
            this.config.setClientThreads(clientThreads);
            return this;
        }

        /**
         * 构建客户端实例。
         *
         * @return Netty 客户端
         */
        public NettyClient build() {
            return new NettyClient(config, handler);
        }
    }
}
