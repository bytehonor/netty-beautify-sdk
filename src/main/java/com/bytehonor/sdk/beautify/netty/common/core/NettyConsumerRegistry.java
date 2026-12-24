package com.bytehonor.sdk.beautify.netty.common.core;

import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * NettyConsumer 注册表。
 * <p>
 * 使用 subject 作为 key，供 NettyMessageDispatcher 分发 payload，支持运行期并发读取。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyConsumerRegistry {

    private static final Logger LOG = LoggerFactory.getLogger(NettyConsumerRegistry.class);

    private final ConcurrentHashMap<String, NettyConsumer> map;

    public NettyConsumerRegistry() {
        this.map = new ConcurrentHashMap<String, NettyConsumer>();
    }

    public Set<Entry<String, NettyConsumer>> entries() {
        return map.entrySet();
    }

    public Set<String> subjects() {
        return map.keySet();
    }

    /**
     * 注册消费者，同一 subject 重复注册会立即抛出异常，避免多个消费者争抢同一 subject。
     *
     * 20261224
     *
     * @param consumer 业务消费者
     */
    public void add(NettyConsumer consumer) {
        Objects.requireNonNull(consumer, "consumer");
        String subject = consumer.subject();
        Objects.requireNonNull(subject, "subject");
        if (subject.isEmpty()) {
            throw new IllegalArgumentException("subject must not be empty");
        }
        NettyConsumer old = map.putIfAbsent(subject, consumer);
        if (old != null) {
            throw new IllegalStateException("consumer already registered, subject:" + subject);
        }
        LOG.info("consumer registered, subject:{}", subject);
    }

    /**
     * 根据 subject 查找消费者。
     *
     * @param subject 订阅主题
     * @return 对应消费者，不存在时返回 null
     */
    public NettyConsumer get(String subject) {
        if (subject == null || subject.isEmpty()) {
            return null;
        }
        return map.get(subject);
    }
}
