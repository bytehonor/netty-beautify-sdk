package com.bytehonor.sdk.beautify.netty.client;

import com.bytehonor.sdk.beautify.netty.common.core.NettyIdleStateChecker;
import com.bytehonor.sdk.beautify.netty.common.core.NettyLengthFrameDecoder;
import com.bytehonor.sdk.beautify.netty.common.model.NettyClientConfig;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;

/**
 * 客户端 Pipeline 初始化器。
 * <p>
 * 处理顺序：空闲检测 -> 协议帧拆包 -> 入站消息处理 -> 心跳事件处理。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyClientInitializer extends ChannelInitializer<SocketChannel> {

    private final String stamp;

    private final NettyClientConfig config;

    private final NettyClientHandler handler;

    public NettyClientInitializer(String stamp, NettyClientConfig config, NettyClientHandler handler) {
        this.stamp = stamp;
        this.config = config;
        this.handler = handler;
    }

    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();
        pipeline.addLast(new NettyIdleStateChecker(config.getReadIdleSeconds(), config.getWriteIdleSeconds(),
                config.getAllIdleSeconds()));
        pipeline.addLast(new NettyLengthFrameDecoder());
        pipeline.addLast(new NettyClientInboundHandler(stamp, handler));
        pipeline.addLast(new NettyClientHeartbeatHandler());
    }
}
