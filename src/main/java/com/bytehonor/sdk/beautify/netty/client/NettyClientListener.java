package com.bytehonor.sdk.beautify.netty.client;

/**
 * 客户端生命周期监听器。
 * <p>
 * 只负责连接生命周期和异常回调，不处理业务消息；业务消息通过 Builder 显式注册
 * {@link com.bytehonor.sdk.beautify.netty.common.core.NettyConsumer} 处理。
 * 所有方法默认空实现，按需覆盖即可。
 * </p>
 *
 * 20261224
 *
 * @author lijianqiang
 *
 */
public interface NettyClientListener {

    /**
     * 客户端连接建立后触发。
     *
     * @param stamp 通道标识
     */
    default void onOpen(String stamp) {
    }

    /**
     * 客户端连接关闭后触发。
     *
     * @param stamp 通道标识
     * @param msg   关闭原因说明
     */
    default void onClosed(String stamp, String msg) {
    }

    /**
     * 客户端连接或处理异常时触发。
     *
     * @param stamp 通道标识
     * @param error 异常对象
     */
    default void onError(String stamp, Throwable error) {
    }
}
