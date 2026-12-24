package com.bytehonor.sdk.beautify.netty.server;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.beautify.netty.common.cache.ChannelCacheHolder;
import com.bytehonor.sdk.beautify.netty.common.cache.StampChannelHolder;
import com.bytehonor.sdk.beautify.netty.common.core.NettyInboundPoolExecutor;
import com.bytehonor.sdk.beautify.netty.common.util.NettyChannelUtils;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

/**
 * 服务端入站事件处理器。
 * <p>
 * 负责把连接生命周期同步到缓存和业务回调，并将收到的 ByteBuf 交给公共线程池解析。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyServerInboundHandler extends ChannelInboundHandlerAdapter {

    private static final Logger LOG = LoggerFactory.getLogger(NettyServerInboundHandler.class);

    private final NettyServerHandler handler;

    private final AtomicBoolean connected = new AtomicBoolean(false);

    private final AtomicBoolean disconnected = new AtomicBoolean(false);

    public NettyServerInboundHandler(NettyServerHandler handler) {
        Objects.requireNonNull(handler, "handler");
        this.handler = handler;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        String stamp = NettyChannelUtils.stamp(ctx.channel());
        NettyInboundPoolExecutor.onMessage(stamp, msg, handler::onMessage);
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        Channel channel = ctx.channel();
        String stamp = NettyChannelUtils.stamp(channel);
        LOG.info("channelActive remoteAddress:{}, stamp:{}", NettyChannelUtils.remoteAddress(channel), stamp);
        if (connected.compareAndSet(false, true)) {
            ChannelCacheHolder.add(channel);
            StampChannelHolder.put(stamp, channel);
            try {
                handler.onConnected(stamp);
            } catch (Exception e) {
                LOG.error("handler onConnected error, stamp:{}", stamp, e);
            }
        }
        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        onDisconnected(ctx.channel(), "channelInactive");
        super.channelInactive(ctx);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        Channel channel = ctx.channel();
        String stamp = NettyChannelUtils.stamp(channel);
        LOG.error("exceptionCaught remoteAddress:{}, stamp:{}", NettyChannelUtils.remoteAddress(channel), stamp, cause);
        onDisconnected(channel, cause == null ? "exception" : String.valueOf(cause.getMessage()));
        ctx.close();
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        if (connected.get()) {
            onDisconnected(ctx.channel(), "handlerRemoved");
        }
        super.handlerRemoved(ctx);
    }

    private void onDisconnected(Channel channel, String msg) {
        if (disconnected.compareAndSet(false, true) == false) {
            return;
        }
        String stamp = NettyChannelUtils.stamp(channel);
        LOG.info("onDisconnected remoteAddress:{}, stamp:{}, reason:{}", NettyChannelUtils.remoteAddress(channel), stamp,
                msg);
        ChannelCacheHolder.remove(channel);
        StampChannelHolder.remove(stamp, channel);
        if (connected.get()) {
            try {
                handler.onDisconnected(stamp);
            } catch (Exception e) {
                LOG.error("handler onDisconnected error, stamp:{}", stamp, e);
            }
        }
    }
}
