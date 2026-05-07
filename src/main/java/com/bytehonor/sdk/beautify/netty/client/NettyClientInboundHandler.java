package com.bytehonor.sdk.beautify.netty.client;

import java.util.Objects;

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

    public NettyClientInboundHandler(String stamp, NettyClientHandler handler) {
        Objects.requireNonNull(stamp, "stamp");
        Objects.requireNonNull(handler, "handler");

        this.stamp = stamp;
        this.handler = handler;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        // 读取服务端下发消息，后续由公共入站线程池解析协议帧。
        onMessage(stamp, msg);
    }

    private void onMessage(String stamp, Object msg) {
        NettyInboundPoolExecutor.onMessage(stamp, msg, handler::onMessage);
    }

    // 当连接建立后注册通道，并通知业务回调。
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        onOpen(ctx.channel());
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        Channel channel = ctx.channel();
        String remoteAddress = NettyChannelUtils.remoteAddress(channel);
        LOG.error("exceptionCaught remoteAddress:{}, stamp:{}, error", remoteAddress, stamp, cause);
        onClosed(channel, cause.getMessage());
        ctx.close();
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        Channel channel = ctx.channel();
        String remoteAddress = NettyChannelUtils.remoteAddress(channel);
        LOG.info("handlerRemoved remoteAddress:{}, stamp:{}", remoteAddress, stamp);
        onClosed(channel, "handlerRemoved");
    }

    private void onClosed(Channel channel, String msg) {
        // 连接关闭时同时清理全局通道集合和 stamp -> channel 映射。
        ChannelCacheHolder.remove(channel);
        StampChannelHolder.remove(stamp);
        handler.onClosed(stamp, msg);
    }

    private void onOpen(Channel channel) {
        LOG.info("channelActive remoteAddress:{}, stamp:{}", channel.remoteAddress().toString(), stamp);
        // 客户端使用固定 stamp 绑定当前连接，供 NettyMessageSender 后续定位通道。
        ChannelCacheHolder.add(channel);
        StampChannelHolder.put(stamp, channel);
        handler.onOpen(stamp);
    }
}
