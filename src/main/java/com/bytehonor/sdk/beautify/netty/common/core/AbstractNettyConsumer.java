package com.bytehonor.sdk.beautify.netty.common.core;

import com.bytehonor.sdk.beautify.netty.common.model.NettyPayload;

/**
 * 强类型业务消费者基类。
 * <p>
 * 自动使用 target() 的类型全限定名作为 subject，并将 NettyPayload 反序列化后交给 process。
 * </p>
 *
 * @author lijianqiang
 *
 * @param <T> 业务对象类型
 */
public abstract class AbstractNettyConsumer<T> implements NettyConsumer {

    @Override
    public final String subject() {
        return target().getName();
    }

    @Override
    public final void consume(String stamp, NettyPayload payload) {
        process(stamp, payload.toObject(target()));
    }

    /**
     * 返回当前消费者处理的业务类型。
     *
     * @return 业务对象类型
     */
    public abstract Class<T> target();

    /**
     * 处理已反序列化的业务对象。
     *
     * @param stamp  通道标识
     * @param target 业务对象
     */
    public abstract void process(String stamp, T target);
}
