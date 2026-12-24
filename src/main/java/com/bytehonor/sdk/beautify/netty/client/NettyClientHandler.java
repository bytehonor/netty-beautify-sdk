package com.bytehonor.sdk.beautify.netty.client;

/**
 * 客户端内部管道回调接口，仅供 SDK 内部适配器与 InboundHandler 使用，不对外暴露。
 * <p>
 * stamp 是客户端连接的通道标识，text 是 NettyMessage 的 JSON 文本。
 * </p>
 *
 * @author lijianqiang
 *
 */
interface NettyClientHandler {

    /**
     * 客户端连接建立后触发。
     *
     * @param stamp 通道标识
     */
    public void onOpen(String stamp);

    /**
     * 客户端连接关闭后触发。
     *
     * @param stamp 通道标识
     * @param msg   关闭原因说明
     */
    public void onClosed(String stamp, String msg);

    /**
     * 客户端连接或处理异常时触发。
     *
     * @param stamp 通道标识
     * @param error 异常对象
     */
    public void onError(String stamp, Throwable error);

    /**
     * 收到服务端消息时触发。
     *
     * @param stamp 通道标识
     * @param text  NettyMessage 的 JSON 文本
     */
    public void onMessage(String stamp, String text);
}
