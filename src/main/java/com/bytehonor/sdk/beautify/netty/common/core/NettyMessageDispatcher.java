package com.bytehonor.sdk.beautify.netty.common.core;

import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.beautify.netty.common.model.NettyMessage;
import com.bytehonor.sdk.beautify.netty.common.model.NettyPayload;

/**
 * Netty 逻辑消息分发器。
 * <p>
 * 将 JSON 文本解析为 {@link NettyMessage} 后按 method 分流：ping 自动回复 pong， payload 按
 * subject 找到消费者处理。
 * </p>
 * 
 * @author lijianqiang
 *
 */
public final class NettyMessageDispatcher {

    private static final Logger LOG = LoggerFactory.getLogger(NettyMessageDispatcher.class);

    private final NettyConsumerRegistry registry;

    public NettyMessageDispatcher() {
        this.registry = new NettyConsumerRegistry();
    }

    public static NettyMessageDispatcher of(List<NettyConsumer> consumers) {
        Objects.requireNonNull(consumers, "consumers");
        NettyMessageDispatcher dispatcher = new NettyMessageDispatcher();
        for (NettyConsumer consumer : consumers) {
            dispatcher.addConsumer(consumer);
        }
        return dispatcher;
    }

    /**
     * 注册业务消费者。
     *
     * @param consumer 按 subject 消费 payload 的消费者
     */
    public final void addConsumer(NettyConsumer consumer) {
        this.registry.add(consumer);
    }

    /**
     * 处理一条入站消息文本。
     *
     * @param stamp 通道标识
     * @param text  NettyMessage 的 JSON 文本
     */
    public final void onMessage(final String stamp, final String text) {
        if (text == null) {
            LOG.warn("message text null, stamp:{}", stamp);
            return;
        }
        handleText(stamp, text);
    }

    private void handleText(String stamp, String text) {
        final NettyMessage message = NettyMessage.fromJson(text);
        if (LOG.isDebugEnabled()) {
            LOG.debug("process method:{}, subject:{}, stamp:{}", message.getMethod(), message.getSubject(), stamp);
        }

        final String method = message.getMethod();
        if (method == null) {
            LOG.error("method null, text:{}", text);
            return;
        }

        switch (method) {
        case NettyMessage.PING:
            NettyMessageSender.pong(stamp);
            break;
        case NettyMessage.PONG:
            doPong(stamp);
            break;
        case NettyMessage.PAYLOAD:
            doPayload(stamp, message);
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
     * 处理业务 payload 消息，subject 找不到消费者时只记录日志。
     */
    private void doPayload(String stamp, NettyMessage message) {
        String subject = message.getSubject();
        if (subject == null || subject.isEmpty()) {
            LOG.warn("subject empty, body:{}, stamp:{}", message.abbreviateBody(), stamp);
            return;
        }
        NettyConsumer consumer = registry.get(subject);
        if (consumer == null) {
            LOG.warn("consumer null, subject:{}, body:{}, stamp:{}", subject, message.abbreviateBody(), stamp);
            return;
        }
        consumer.consume(stamp, NettyPayload.of(subject, message.getBody()));
    }

}
