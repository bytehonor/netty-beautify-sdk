package com.bytehonor.sdk.beautify.netty.client;

import com.bytehonor.sdk.beautify.netty.common.core.NettyIdleStateChecker;
import com.bytehonor.sdk.beautify.netty.common.core.NettyLengthFrameDecoder;
import com.bytehonor.sdk.beautify.netty.common.model.NettyClientConfig;
import com.bytehonor.sdk.beautify.netty.common.util.NettySslUtils;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslHandler;

/**
 * 客户端 SSL Pipeline 初始化器。
 * <p>
 * 在普通客户端 Pipeline 前按配置增加 SSL Handler。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyClientSslInitializer extends ChannelInitializer<SocketChannel> {

    private final String stamp;

    private final NettyClientConfig config;

    private final NettyClientHandler handler;

    public NettyClientSslInitializer(String stamp, NettyClientConfig config, NettyClientHandler handler) {
        this.stamp = stamp;
        this.config = config;
        this.handler = handler;
    }

    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();
        if (config.isSsl()) {
            // sslEngine=true 时直接使用 JDK SSLEngine，否则使用 Netty SslContext。
            if (config.isSslEngine()) {
                pipeline.addFirst("ssl", new SslHandler(NettySslUtils.clientSsl(config.getSslPassword())));
            } else {
                SslContext sslContext = NettySslUtils.client(config.getSslPassword());
                pipeline.addFirst("ssl", sslContext.newHandler(ch.alloc()));
            }
        }

        // 自定义空闲检测，触发 IdleStateEvent 后交给后续心跳 Handler 处理。
//        pipeline.addLast(new IdleStateHandler(config.getReadIdleSeconds(), config.getWritIdleSeconds(),
//                config.getAllIdleSeconds()));
        pipeline.addLast(new NettyIdleStateChecker());

        // 按自定义协议的 length 字段拆包，解决 TCP 粘包/半包。
        pipeline.addLast(new NettyLengthFrameDecoder());
        pipeline.addLast(new NettyClientInboundHandler(stamp, handler));

        // 字符串
        // ByteBuf buf =
        // Unpooled.copiedBuffer(ProtocolConstants.END.getBytes(CharsetUtil.UTF_8));
        // pipeline.addLast(new DelimiterBasedFrameDecoder(2 * 1024, buf));
        // pipeline.addLast(new StringDecoder(CharsetUtil.UTF_8));
        // pipeline.addLast(new StringEncoder(CharsetUtil.UTF_8));
        pipeline.addLast(new NettyClientHeartBeatHandler());

    }
}
