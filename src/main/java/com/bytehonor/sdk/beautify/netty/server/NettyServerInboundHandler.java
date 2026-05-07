package com.bytehonor.sdk.beautify.netty.server;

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

    public NettyServerInboundHandler(NettyServerHandler handler) {
        Objects.requireNonNull(handler, "handler");

        this.handler = handler;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        // 读取客户端上行消息，后续由公共入站线程池解析协议帧。
        Channel channel = ctx.channel();
        String stamp = NettyChannelUtils.stamp(channel);
        onMessage(stamp, msg);
    }

    private void onMessage(String stamp, Object msg) {
        NettyInboundPoolExecutor.onMessage(stamp, msg, handler::onMessage);
    }

    /**
     * 
     * @param ctx   当前的应用上下文
     * @param cause Throwable是异常和Error的顶级接口,此处就是异常
     * @throws Exception
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        Channel channel = ctx.channel();
        String remoteAddress = NettyChannelUtils.remoteAddress(channel);
        String stamp = NettyChannelUtils.stamp(channel);
        LOG.error("exceptionCaught remoteAddress:{}, stamp:{}, error", remoteAddress, stamp, cause);
        onDisconnected(channel, remoteAddress, stamp);
        ctx.close();
    }

    /**
     * 当客户连接服务端之后（打开链接） 获取客户端的channel，并且放到ChannelGroup中去进行管理
     */
    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        Channel channel = ctx.channel();
        String remoteAddress = NettyChannelUtils.remoteAddress(channel);
        String stamp = NettyChannelUtils.stamp(channel);
        LOG.info("handlerAdded remoteAddress:{}, channelId:{}", remoteAddress, channel.id().asLongText());
        onConnected(channel, remoteAddress, stamp);
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        Channel channel = ctx.channel();
        String remoteAddress = NettyChannelUtils.remoteAddress(channel);
        String stamp = NettyChannelUtils.stamp(channel);
        onDisconnected(channel, remoteAddress, stamp);
    }

    private void onDisconnected(Channel channel, String remoteAddress, String stamp) {
        LOG.info("onDisconnected remoteAddress:{}, stamp:{}", remoteAddress, stamp);

        // 连接断开时同时清理全局通道集合和 stamp -> channel 映射。
        ChannelCacheHolder.remove(channel);
        StampChannelHolder.remove(stamp);
        handler.onDisconnected(stamp);
    }

    private void onConnected(Channel channel, String remoteAddress, String stamp) {
        LOG.info("onConnected remoteAddress:{}, stamp:{}", remoteAddress, stamp);

        // 服务端使用 Netty channelId 作为 stamp，供后续发送消息定位通道。
        ChannelCacheHolder.add(channel);
        StampChannelHolder.put(stamp, channel);
        handler.onConnected(stamp);
    }

}
