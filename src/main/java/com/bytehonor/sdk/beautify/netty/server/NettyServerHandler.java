package com.bytehonor.sdk.beautify.netty.server;

/**
 * 服务端内部管道回调接口，仅供 SDK 内部适配器与 InboundHandler 使用，不对外暴露。
 * <p>
 * stamp 是服务端侧连接的通道标识，text 是 NettyMessage 的 JSON 文本。
 * </p>
 *
 * @author lijianqiang
 *
 */
interface NettyServerHandler {

    /**
     * 服务端端口绑定成功后触发。
     */
    public void onStarted();

    /**
     * 服务端启动失败时触发。
     *
     * @param error 异常对象
     */
    public void onFailed(Throwable error);

    /**
     * 收到客户端消息时触发。
     *
     * @param stamp 通道标识
     * @param text  NettyMessage 的 JSON 文本
     */
    public void onMessage(String stamp, String text);

    /**
     * 客户端连接断开后触发。
     *
     * @param stamp 通道标识
     */
    public void onDisconnected(String stamp);

    /**
     * 客户端连接建立后触发。
     *
     * @param stamp 通道标识
     */
    public void onConnected(String stamp);

}
