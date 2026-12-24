package com.bytehonor.sdk.beautify.netty.common.core;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.beautify.netty.common.model.NettyFrame;
import com.bytehonor.sdk.beautify.netty.common.model.NettyMessage;
import com.bytehonor.sdk.beautify.netty.common.model.NettyPayload;

/**
 * Netty 消息接收分发器。
 * <p>
 * 将 NettyFrame 按 method 分流：ping 自动回复 pong，payload 按 subject 找到消费者处理。
 * </p>
 * 
 * @author lijianqiang
 *
 */
public final class NettyMessageReceiver {

    private static final Logger LOG = LoggerFactory.getLogger(NettyMessageReceiver.class);

    private final NettyConsumerFactory factory;

    public NettyMessageReceiver() {
        this.factory = new NettyConsumerFactory();
    }

    /**
     * 注册业务消费者。
     *
     * @param consumer 按 subject 消费 payload 的消费者
     */
    public final void addConsumer(NettyConsumer consumer) {
        Objects.requireNonNull(consumer, "consumer");
        this.factory.add(consumer);
    }

    /**
     * 处理一条入站消息。
     *
     * @param message 入站消息上下文
     */
    public final void onMessage(final NettyMessage message) {
        if (message == null) {
            LOG.warn("message null");
            return;
        }

        handle(message);
    }

    private void handle(NettyMessage message) {
        final String stamp = message.getStamp();
        // text 是 NettyFrame 的 JSON 文本，先还原为逻辑消息帧再按 method 分发。
        final NettyFrame frame = NettyFrame.fromJson(message.getText());
        if (LOG.isDebugEnabled()) {
            LOG.debug("process method:{}, subject:{}, stamp:{}", frame.getMethod(), frame.getSubject(), stamp);
        }

        final String method = frame.getMethod();
        if (method == null) {
            LOG.error("method null, message:{}", message.getText());
            return;
        }

        switch (method) {
        case NettyFrame.PING:
            NettyMessageSender.pong(stamp);
            break;
        case NettyFrame.PONG:
            doPong(stamp);
            break;
        case NettyFrame.PAYLOAD:
            doPayload(stamp, frame);
            break;
        default:
            LOG.warn("unknown method:{}", method);
            break;
        }
    }

    private void doPong(String stamp) {
        LOG.debug("stamp:{}", stamp);
    }

    /**
     * 处理业务 payload 帧，subject 找不到消费者时只记录日志。
     */
    private void doPayload(String stamp, NettyFrame frame) {
        String subject = frame.getSubject();
        if (subject == null || subject.isEmpty()) {
            LOG.warn("subject empty, body:{}, stamp:{}", frame.abbreviateBody(), stamp);
            return;
        }
        NettyConsumer consumer = factory.get(subject);
        if (consumer == null) {
            LOG.warn("consumer null, subject:{}, body:{}, stamp:{}", subject, frame.abbreviateBody(), stamp);
            return;
        }
        consumer.consume(stamp, NettyPayload.of(subject, frame.getBody()));
    }
}
