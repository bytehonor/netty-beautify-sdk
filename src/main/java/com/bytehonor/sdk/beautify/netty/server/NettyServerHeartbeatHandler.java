package com.bytehonor.sdk.beautify.netty.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.beautify.netty.common.util.NettyChannelUtils;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;

/**
 * 服务端空闲事件处理器。
 * <p>
 * 当客户端连接达到 ALL_IDLE 状态时关闭连接，缓存和回调清理统一由
 * {@link NettyServerInboundHandler} 的 channelInactive 处理。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyServerHeartbeatHandler extends ChannelInboundHandlerAdapter {

    private static final Logger LOG = LoggerFactory.getLogger(NettyServerHeartbeatHandler.class);

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent event = (IdleStateEvent) evt;
            if (LOG.isDebugEnabled()) {
                LOG.debug("state:{}", event.state().name());
            }
            if (event.state() == IdleState.ALL_IDLE) {
                Channel channel = ctx.channel();
                String stamp = NettyChannelUtils.stamp(channel);
                LOG.info("idle client close, stamp:{}, remoteAddress:{}", stamp,
                        NettyChannelUtils.remoteAddress(channel));
                ctx.close();
            }
            return;
        }
        super.userEventTriggered(ctx, evt);
    }

}
