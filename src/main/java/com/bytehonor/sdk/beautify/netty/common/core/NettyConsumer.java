package com.bytehonor.sdk.beautify.netty.common.core;

import com.bytehonor.sdk.beautify.netty.common.model.NettyPayload;

/**
 * 业务载荷消费者。
 * <p>
 * subject 用于和 NettyMessage.subject 匹配，consume 处理反序列化前的 NettyPayload。
 * </p>
 *
 * @author lijianqiang
 *
 */
public interface NettyConsumer {

    /**
     * 返回当前消费者关注的 subject。
     *
     * @return 订阅主题，通常为业务类型全限定名
     */
    public String subject();

    /**
     * 消费业务载荷。
     *
     * @param stamp   通道标识
     * @param payload 业务载荷
     */
    public void consume(String stamp, NettyPayload payload);
}
