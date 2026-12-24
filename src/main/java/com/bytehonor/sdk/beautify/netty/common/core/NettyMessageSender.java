package com.bytehonor.sdk.beautify.netty.common.core;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.beautify.netty.common.cache.StampChannelHolder;
import com.bytehonor.sdk.beautify.netty.common.exception.NettyBeautifyException;
import com.bytehonor.sdk.beautify.netty.common.model.NettyMessage;
import com.bytehonor.sdk.beautify.netty.common.model.NettyPayload;
import com.bytehonor.sdk.beautify.netty.common.util.NettyFrameCodec;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;

/**
 * Netty 消息发送器。
 * <p>
 * 支持直接发送 ping/pong/payload，写入操作由 Netty Channel 自身串行化并保持单连接顺序。
 * </p>
 *
 * @author lijianqiang
 *
 */
public final class NettyMessageSender {

    private static final Logger LOG = LoggerFactory.getLogger(NettyMessageSender.class);

    private NettyMessageSender() {
    }

    /**
     * 直接发送 ping 心跳帧。
     *
     * @param stamp 通道标识
     */
    public static void ping(String stamp) {
        Objects.requireNonNull(stamp, "stamp");
        doSendMessage(stamp, NettyMessage.ping());
    }

    /**
     * 直接发送 pong 心跳响应帧。
     *
     * @param stamp 通道标识
     */
    public static void pong(String stamp) {
        Objects.requireNonNull(stamp, "stamp");
        doSendMessage(stamp, NettyMessage.pong());
    }

    /**
     * 直接发送业务载荷，连接异常时抛出异常。
     *
     * @param stamp   通道标识
     * @param payload 业务载荷
     */
    public static void send(String stamp, NettyPayload payload) {
        Objects.requireNonNull(stamp, "stamp");
        Objects.requireNonNull(payload, "payload");
        doSendMessage(stamp, NettyMessage.payload(payload));
    }

    /**
     * 异步发送业务载荷，异常仅记录日志。写入保序由 Netty Channel 保证。
     *
     * @param stamp   通道标识
     * @param payload 业务载荷
     */
    public static void add(String stamp, NettyPayload payload) {
        Objects.requireNonNull(stamp, "stamp");
        Objects.requireNonNull(payload, "payload");
        try {
            send(stamp, payload);
        } catch (Exception e) {
            LOG.error("send payload failed, stamp:{}, subject:{}", stamp, payload.getSubject(), e);
        }
    }

    private static void doSendMessage(String stamp, NettyMessage message) {
        Channel channel = StampChannelHolder.get(stamp);
        if (channel == null) {
            throw new NettyBeautifyException("channel not exist, stamp:" + stamp);
        }
        if (channel.isActive() == false) {
            LOG.debug("send message failed, stamp:{} is not active", stamp);
            throw new NettyBeautifyException("channel is not active");
        }
        if (channel.isOpen() == false) {
            LOG.debug("send message failed, stamp:{} is not open", stamp);
            throw new NettyBeautifyException("channel is not open");
        }

        byte[] bytes = NettyFrameCodec.build(message.toString());
        if (LOG.isDebugEnabled()) {
            LOG.debug("send method:{}, bytes:{}, stamp:{}", message.getMethod(), bytes.length, stamp);
        }
        ByteBuf buf = Unpooled.wrappedBuffer(bytes);
        ChannelFuture future = channel.writeAndFlush(buf);
        future.addListener(f -> {
            if (f.isSuccess() == false) {
                LOG.error("write message failed, stamp:{}, method:{}", stamp, message.getMethod(), f.cause());
                if (channel.isOpen()) {
                    channel.close();
                }
            }
        });
    }
}
