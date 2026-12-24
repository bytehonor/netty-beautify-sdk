package com.bytehonor.sdk.beautify.netty.server;

/**
 * 服务端生命周期监听器。
 * <p>
 * 只负责服务端启动状态和连接生命周期回调，不处理业务消息；业务消息通过 Builder
 * 显式注册 {@link com.bytehonor.sdk.beautify.netty.common.core.NettyConsumer} 处理。
 * 所有方法默认空实现，按需覆盖即可。
 * </p>
 *
 * 20261224
 *
 * @author lijianqiang
 *
 */
public interface NettyServerListener {

    /**
     * 服务端端口绑定成功后触发。
     */
    default void onStarted() {
    }

    /**
     * 服务端启动失败时触发。
     *
     * @param error 异常对象
     */
    default void onFailed(Throwable error) {
    }

    /**
     * 客户端连接建立后触发。
     *
     * @param stamp 通道标识
     */
    default void onConnected(String stamp) {
    }

    /**
     * 客户端连接断开后触发。
     *
     * @param stamp 通道标识
     */
    default void onDisconnected(String stamp) {
    }
}
