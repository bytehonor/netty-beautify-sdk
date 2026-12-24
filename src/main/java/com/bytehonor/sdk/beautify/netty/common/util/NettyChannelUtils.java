package com.bytehonor.sdk.beautify.netty.common.util;

import java.net.SocketAddress;

import io.netty.channel.Channel;

/**
 * Netty Channel 辅助工具。
 * <p>
 * 统一生成通道标识和日志描述文本。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyChannelUtils {

    private static final String PREFIX = "netty-stamp@";

    /**
     * 使用 ChannelId 长文本作为服务端侧通道标识。
     *
     * @param channel Netty 通道
     * @return 通道标识
     */
    public static String stamp(Channel channel) {
        return channel.id().asLongText();
    }

    /**
     * 使用 host:port 生成客户端侧固定通道标识。
     *
     * @param host 服务端地址
     * @param port 服务端端口
     * @return 通道标识
     */
    public static String stamp(String host, int port) {
        return new StringBuilder().append(PREFIX).append(host).append(":").append(port).toString();
    }

    /**
     * 获取远端地址，无法获取时返回 unknown。
     *
     * @param channel Netty 通道
     * @return 远端地址文本
     */
    public static String remoteAddress(Channel channel) {
        if (channel == null) {
            return "unknown";
        }
        SocketAddress remoteAddress = channel.remoteAddress();
        if (remoteAddress == null) {
            return "unknown";
        }
        return remoteAddress.toString();
    }

    /**
     * 生成通道日志描述。
     *
     * @param channel Netty 通道
     * @return 通道描述文本
     */
    public static String describeChannel(Channel channel) {
        StringBuilder sb = new StringBuilder();
        sb.append("remoteAddress:").append(remoteAddress(channel));
        if (channel != null) {
            sb.append(", channelId:").append(channel.id().asLongText());
        }
        return sb.toString();
    }

    /**
     * 生成入站消息日志描述。
     *
     * @param msg 入站消息对象
     * @return 消息描述文本
     */
    public static String describeMessage(Object msg) {
        if (msg == null) {
            return "null";
        }
        return msg.toString();
    }
}
