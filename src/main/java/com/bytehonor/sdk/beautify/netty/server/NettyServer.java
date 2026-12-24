package com.bytehonor.sdk.beautify.netty.server;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.beautify.netty.common.constant.NettyConstants;
import com.bytehonor.sdk.beautify.netty.common.core.NettyConsumer;
import com.bytehonor.sdk.beautify.netty.common.exception.NettyBeautifyException;
import com.bytehonor.sdk.beautify.netty.common.model.NettyServerConfig;
import com.bytehonor.sdk.beautify.netty.common.task.NettyTask;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;

/**
 * Netty 服务端入口。
 * <p>
 * 负责创建 ServerBootstrap，并在独立线程中绑定端口启动服务；支持优雅关闭。
 * </p>
 *
 * @author lijianqiang
 *
 */
public final class NettyServer implements AutoCloseable {

    private static final Logger LOG = LoggerFactory.getLogger(NettyServer.class);

    private final int port;

    private final NettyServerHandler handler;

    private final ServerBootstrap bootstrap;

    private final EventLoopGroup bossGroup;

    private final EventLoopGroup workerGroup;

    /**
     * 服务端启动线程，避免 start 调用阻塞业务线程。
     */
    private final Thread thread;

    private final AtomicBoolean started = new AtomicBoolean(false);

    private final AtomicBoolean closed = new AtomicBoolean(false);

    private volatile Channel serverChannel;

    private NettyServer(NettyServerConfig config, NettyServerHandler handler) {
        Objects.requireNonNull(config, "config");
        Objects.requireNonNull(handler, "handler");

        this.port = config.getPort();
        this.handler = handler;
        this.bossGroup = new MultiThreadIoEventLoopGroup(config.getBossThreads(), NioIoHandler.newFactory());
        this.workerGroup = new MultiThreadIoEventLoopGroup(config.getWorkThreads(), NioIoHandler.newFactory());
        this.bootstrap = makeBootstrap(config);
        this.thread = makeThread();
    }

    private ServerBootstrap makeBootstrap(NettyServerConfig config) {
        ServerBootstrap bootstrap = new ServerBootstrap();
        bootstrap.group(bossGroup, workerGroup);
        bootstrap.option(ChannelOption.SO_BACKLOG, NettyConstants.SO_BACKLOG);
        bootstrap.option(ChannelOption.SO_RCVBUF, NettyConstants.SO_RCVBUF);
        bootstrap.childOption(ChannelOption.SO_KEEPALIVE, true);
        bootstrap.channel(NioServerSocketChannel.class);
        bootstrap.handler(new LoggingHandler(LogLevel.INFO));
        bootstrap.childHandler(new NettyServerInitializer(config, handler));
        return bootstrap;
    }

    private Thread makeThread() {
        Thread thread = new Thread(new NettyTask() {
            @Override
            public void handle() {
                doStart();
            }
        });
        thread.setName("netty-server-" + port);
        thread.setDaemon(true);
        return thread;
    }

    /**
     * 异步启动服务端，重复调用不会重复绑定端口。
     */
    public void start() {
        if (closed.get()) {
            throw new NettyBeautifyException("server already closed, port:" + port);
        }
        if (started.compareAndSet(false, true) == false) {
            LOG.warn("Netty server already started, port:{}", port);
            return;
        }
        thread.start();
    }

    private void doStart() {
        LOG.info("Netty server start, port:{}", port);
        try {
            ChannelFuture channelFuture = bootstrap.bind(port).sync();
            serverChannel = channelFuture.channel();
            LOG.info("Netty server bound, port:{}", getBoundPort());
            try {
                handler.onStarted();
            } catch (Exception e) {
                LOG.error("handler onStarted error", e);
            }
        } catch (Exception e) {
            LOG.error("Netty server start error, port:{}", port, e);
            closed.set(true);
            shutdownGroups();
            try {
                handler.onFailed(e);
            } catch (Exception he) {
                LOG.error("handler onFailed error", he);
            }
        }
    }

    /**
     * 返回实际监听端口；端口为 0 时用于获取系统分配的随机端口。
     *
     * @return 实际端口，尚未绑定时返回配置端口
     */
    public int getBoundPort() {
        Channel channel = serverChannel;
        if (channel != null && channel.localAddress() instanceof InetSocketAddress) {
            return ((InetSocketAddress) channel.localAddress()).getPort();
        }
        return port;
    }

    public boolean isStarted() {
        return started.get() && closed.get() == false && serverChannel != null;
    }

    /**
     * 关闭监听通道并释放 EventLoopGroup。
     */
    @Override
    public void close() {
        if (closed.compareAndSet(false, true) == false) {
            return;
        }
        started.set(false);
        Channel channel = serverChannel;
        serverChannel = null;
        if (channel != null) {
            try {
                channel.close().syncUninterruptibly();
            } catch (Exception e) {
                LOG.warn("close server channel error", e);
            }
        }
        shutdownGroups();
        LOG.info("Netty server closed, port:{}", port);
    }

    private void shutdownGroups() {
        bossGroup.shutdownGracefully();
        workerGroup.shutdownGracefully();
    }

    public static Builder builder(int port) {
        return new Builder(port);
    }

    /**
     * NettyServer 构建器。
     *
     * @author lijianqiang
     */
    public static final class Builder {
        private final NettyServerConfig config;
        private final List<NettyConsumer> consumers = new ArrayList<NettyConsumer>();
        private NettyServerHandler handler;
        private NettyServerListener listener;

        private Builder(int port) {
            this.config = NettyServerConfig.of(port);
        }

        /**
         * 设置服务端生命周期监听器。
         * <p>
         * 与 {@link #handler(NettyServerHandler)} 互斥；业务消息请通过
         * {@link #consumer(NettyConsumer)} 或 {@link #consumers(Collection)} 显式注册。
         * </p>
         *
         * 20261224
         *
         * @param listener 服务端生命周期监听器
         * @return 当前构建器
         */
        public Builder listener(NettyServerListener listener) {
            ensureManagedMode("listener");
            this.listener = Objects.requireNonNull(listener, "listener");
            return this;
        }

        /**
         * 显式注册一个业务消费者。
         * <p>
         * 与 {@link #handler(NettyServerHandler)} 互斥；同一 subject 重复注册会在构建时报错。
         * </p>
         *
         * 20261224
         *
         * @param consumer 按 subject 消费 payload 的消费者
         * @return 当前构建器
         */
        public Builder consumer(NettyConsumer consumer) {
            ensureManagedMode("consumer");
            this.consumers.add(Objects.requireNonNull(consumer, "consumer"));
            return this;
        }

        /**
         * 批量显式注册业务消费者，保持传入顺序。
         *
         * 20261224
         *
         * @param consumers 消费者集合
         * @return 当前构建器
         */
        public Builder consumers(Collection<NettyConsumer> consumers) {
            ensureManagedMode("consumers");
            Objects.requireNonNull(consumers, "consumers");
            for (NettyConsumer consumer : consumers) {
                Objects.requireNonNull(consumer, "consumer");
            }
            this.consumers.addAll(consumers);
            return this;
        }

        /**
         * 设置完整的服务端回调处理器。
         * <p>
         * 兼容旧用法，与 {@link #listener(NettyServerListener)}、{@link #consumer(NettyConsumer)}、
         * {@link #consumers(Collection)} 互斥。
         * </p>
         *
         * @param handler 服务端回调处理器
         * @return 当前构建器
         */
        public Builder handler(NettyServerHandler handler) {
            Objects.requireNonNull(handler, "handler");
            if (listener != null || consumers.isEmpty() == false) {
                throw new IllegalStateException(
                        "handler cannot be combined with listener or consumers, use listener/consumer style");
            }
            this.handler = handler;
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
         * 设置 boss/worker 线程数。
         *
         * @param bossThreads boss 线程数
         * @param workThreads worker 线程数
         * @return 当前构建器
         */
        public Builder threads(int bossThreads, int workThreads) {
            this.config.setBossThreads(bossThreads);
            this.config.setWorkThreads(workThreads);
            return this;
        }

        /**
         * 构建服务端实例。
         *
         * @return Netty 服务端
         */
        public NettyServer build() {
            NettyServerHandler resolved = this.handler;
            if (resolved == null) {
                NettyServerListener target = this.listener == null ? new DefaultNettyServerListener() : this.listener;
                resolved = new NettyServerListenerAdapter(target, consumers);
            }
            return new NettyServer(config, resolved);
        }

        /**
         * 一步构建并启动服务端（等价于 build().start()）。
         *
         * 20261224
         *
         * @return 已启动的 Netty 服务端
         */
        public NettyServer start() {
            NettyServer server = build();
            server.start();
            return server;
        }

        private void ensureManagedMode(String method) {
            if (handler != null) {
                throw new IllegalStateException(method + " cannot be combined with handler, use one style");
            }
        }
    }
}
