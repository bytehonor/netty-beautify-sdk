package com.bytehonor.sdk.beautify.netty.server;

import com.bytehonor.sdk.beautify.netty.common.core.NettyIdleStateChecker;
import com.bytehonor.sdk.beautify.netty.common.core.NettyLengthFrameDecoder;
import com.bytehonor.sdk.beautify.netty.common.model.NettyServerConfig;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;

/**
 * 服务端 Pipeline 初始化器。
 * <p>
 * 处理顺序：空闲检测 -> 协议帧拆包 -> 入站消息处理 -> 心跳事件处理。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyServerInitializer extends ChannelInitializer<SocketChannel> {

    private final NettyServerConfig config;

    private final NettyServerHandler handler;

    public NettyServerInitializer(NettyServerConfig config, NettyServerHandler handler) {
        this.config = config;
        this.handler = handler;
    }

    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();
        pipeline.addLast(new NettyIdleStateChecker(config.getReadIdleSeconds(), config.getWriteIdleSeconds(),
                config.getAllIdleSeconds()));
        pipeline.addLast(new NettyLengthFrameDecoder());
        pipeline.addLast(new NettyServerInboundHandler(handler));
        pipeline.addLast(new NettyServerHeartBeatHandler());
    }
}
