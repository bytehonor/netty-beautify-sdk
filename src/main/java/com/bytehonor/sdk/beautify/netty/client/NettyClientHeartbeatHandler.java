package com.bytehonor.sdk.beautify.netty.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;

/**
 * 客户端空闲事件处理器。
 * <p>
 * 当前仅记录空闲状态，重连由心跳发送失败触发，不在此处主动关闭连接。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyClientHeartbeatHandler extends ChannelInboundHandlerAdapter {

    private static final Logger LOG = LoggerFactory.getLogger(NettyClientHeartbeatHandler.class);

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent event = (IdleStateEvent) evt;
            if (LOG.isDebugEnabled()) {
                LOG.debug("idle state:{}, channel:{}", event.state().name(), ctx.channel().id().asLongText());
            }
            if (event.state() == IdleState.ALL_IDLE) {
                LOG.info("client idle, channel:{}", ctx.channel().id().asLongText());
            }
            return;
        }
        super.userEventTriggered(ctx, evt);
    }

}
