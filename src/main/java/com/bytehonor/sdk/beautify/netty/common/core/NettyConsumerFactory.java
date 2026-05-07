package com.bytehonor.sdk.beautify.netty.common.core;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * NettyConsumer 注册表。
 * <p>
 * 使用 subject 作为 key，供 NettyMessageReceiver 分发 payload。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyConsumerFactory {

    private static final Logger LOG = LoggerFactory.getLogger(NettyConsumerFactory.class);

    private final Map<String, NettyConsumer> map;

    public NettyConsumerFactory() {
        this.map = new HashMap<String, NettyConsumer>();
    }

    public Set<Entry<String, NettyConsumer>> entries() {
        return map.entrySet();
    }

    public Set<String> subjects() {
        return map.keySet();
    }

    /**
     * 注册消费者，后注册的同 subject 消费者会覆盖旧值。
     *
     * @param consumer 业务消费者
     */
    public void add(NettyConsumer consumer) {
        Objects.requireNonNull(consumer, "consumer");

        String subject = consumer.subject();
        LOG.info("subject:{}", subject);
        map.put(subject, consumer);
    }

    /**
     * 根据 subject 查找消费者。
     *
     * @param subject 订阅主题
     * @return 对应消费者，不存在时返回 null
     */
    public NettyConsumer get(String subject) {
        Objects.requireNonNull(subject, "subject");

        return map.get(subject);
    }
}
