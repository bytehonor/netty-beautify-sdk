package com.bytehonor.sdk.beautify.netty.client;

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
 * 客户端入站事件处理器。
 * <p>
 * 负责把连接生命周期同步到缓存和业务回调，并将收到的 ByteBuf 交给公共线程池解析。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyClientInboundHandler extends ChannelInboundHandlerAdapter {

    private static final Logger LOG = LoggerFactory.getLogger(NettyClientInboundHandler.class);

    private final String stamp;

    private final NettyClientHandler handler;

    private final AtomicBoolean closed = new AtomicBoolean(false);

    public NettyClientInboundHandler(String stamp, NettyClientHandler handler) {
        Objects.requireNonNull(stamp, "stamp");
        Objects.requireNonNull(handler, "handler");

        this.stamp = stamp;
        this.handler = handler;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        NettyInboundPoolExecutor.onMessage(stamp, msg, handler::onMessage);
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        Channel channel = ctx.channel();
        LOG.info("channelActive remoteAddress:{}, stamp:{}", NettyChannelUtils.remoteAddress(channel), stamp);
        ChannelCacheHolder.add(channel);
        StampChannelHolder.put(stamp, channel);
        try {
            handler.onOpen(stamp);
        } catch (Exception e) {
            LOG.error("handler onOpen error, stamp:{}", stamp, e);
        }
        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        onClosed(ctx.channel(), "channelInactive");
        super.channelInactive(ctx);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        Channel channel = ctx.channel();
        LOG.error("exceptionCaught remoteAddress:{}, stamp:{}", NettyChannelUtils.remoteAddress(channel), stamp, cause);
        onClosed(channel, cause == null ? "exception" : String.valueOf(cause.getMessage()));
        ctx.close();
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        onClosed(ctx.channel(), "handlerRemoved");
        super.handlerRemoved(ctx);
    }

    private void onClosed(Channel channel, String msg) {
        if (closed.compareAndSet(false, true) == false) {
            return;
        }
        ChannelCacheHolder.remove(channel);
        StampChannelHolder.remove(stamp, channel);
        try {
            handler.onClosed(stamp, msg);
        } catch (Exception e) {
            LOG.error("handler onClosed error, stamp:{}", stamp, e);
        }
    }
}
