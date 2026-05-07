package com.bytehonor.sdk.beautify.netty.common.core;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;

import com.bytehonor.sdk.beautify.netty.common.cache.StampChannelHolder;
import com.bytehonor.sdk.beautify.netty.common.exception.NettyBeautifyException;
import com.bytehonor.sdk.beautify.netty.common.model.NettyFrame;
import com.bytehonor.sdk.beautify.netty.common.model.NettyPayload;
import com.bytehonor.sdk.beautify.netty.common.task.NettySendTask;
import com.bytehonor.sdk.beautify.netty.common.util.NettyDataUtils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;

/**
 * Netty 消息发送器。
 * <p>
 * 支持直接发送 ping/pong/payload，也支持把业务 payload 放入单线程队列顺序发送。
 * </p>
 * 
 * @author lijianqiang
 *
 */
public final class NettyMessageSender {

    private static final Logger LOG = LoggerFactory.getLogger(NettyMessageSender.class);

    private static final String NAMED = "netty-message-sender-";

    private final ExecutorService service;

    private NettyMessageSender() {
        this.service = Executors.newFixedThreadPool(1, new CustomizableThreadFactory(NAMED));
    }

    private static class LazyHolder {
        private static NettyMessageSender SINGLE = new NettyMessageSender();
    }

    private static NettyMessageSender self() {
        return LazyHolder.SINGLE;
    }

    /**
     * 直接发送 ping 心跳帧。
     *
     * @param stamp 通道标识
     */
    public static void ping(String stamp) {
        Objects.requireNonNull(stamp, "stamp");

        // 不能放队列里, 抛异常上层捕获不到则无法重连
        doSendFrame(stamp, NettyFrame.ping());
    }

    /**
     * 直接发送 pong 心跳响应帧。
     *
     * @param stamp 通道标识
     */
    public static void pong(String stamp) {
        Objects.requireNonNull(stamp, "stamp");

        // 不能放队列里
        doSendFrame(stamp, NettyFrame.pong());
    }

    /**
     * 直接发送业务载荷。
     *
     * @param stamp   通道标识
     * @param payload 业务载荷
     */
    public static void send(String stamp, NettyPayload payload) {
        Objects.requireNonNull(stamp, "stamp");
        Objects.requireNonNull(payload, "payload");

        doSendFrame(stamp, NettyFrame.payload(payload));
    }

    /**
     * 将业务载荷放入单线程发送队列。
     *
     * @param stamp   通道标识
     * @param payload 业务载荷
     */
    public static void add(String stamp, NettyPayload payload) {
        Objects.requireNonNull(stamp, "stamp");
        Objects.requireNonNull(payload, "payload");

        self().service.execute(NettySendTask.of(stamp, payload));
    }

    /**
     * 根据 stamp 查找通道，构建协议字节后写入 Netty Channel。
     */
    private static void doSendFrame(String stamp, NettyFrame frame) {
        Channel channel = StampChannelHolder.get(stamp);
        if (channel == null) {
            throw new NettyBeautifyException("channel not exist, stamp:" + stamp);
        }

        if (channel.isActive() == false) {
            LOG.debug("send bytes failed, stamp:{} is not active", stamp);
            throw new NettyBeautifyException("channel is not active");
        }

        if (channel.isOpen() == false) {
            LOG.debug("send bytes failed, stamp:{} is not open", stamp);
            throw new NettyBeautifyException("channel is not open");
        }

        byte[] bytes = NettyDataUtils.build(frame.toString());
        if (LOG.isDebugEnabled()) {
            LOG.debug("send method:{}, bytes:{}, stamp:{}", frame.getMethod(), bytes.length, stamp);
        }

        ByteBuf buf = Unpooled.buffer();// Netty 需要用 ByteBuf 传输
        buf.writeBytes(bytes);
        channel.writeAndFlush(buf);
    }
}
