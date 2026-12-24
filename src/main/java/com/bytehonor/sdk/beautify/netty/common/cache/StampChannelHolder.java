package com.bytehonor.sdk.beautify.netty.common.cache;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import com.bytehonor.sdk.beautify.netty.common.constant.NettyConstants;

import io.netty.channel.Channel;

/**
 * stamp 到 Channel 的全局映射缓存。
 * <p>
 * 发送消息时通过 stamp 找到目标连接；断开时按 channel 条件移除，避免旧连接误删新连接。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class StampChannelHolder {

    private static final int CAP = NettyConstants.CAPACITY;

    /**
     * key 为通道标识 stamp，value 为 Netty Channel。
     */
    private static final ConcurrentHashMap<String, Channel> MAP = new ConcurrentHashMap<String, Channel>(CAP);

    public static int size() {
        return MAP.size();
    }

    /**
     * 绑定 stamp 和通道。
     *
     * @param stamp   通道标识
     * @param channel Netty 通道
     */
    public static void put(String stamp, Channel channel) {
        Objects.requireNonNull(stamp, "stamp");
        Objects.requireNonNull(channel, "channel");

        MAP.put(stamp, channel);
    }

    /**
     * 按 stamp 查找通道。
     *
     * @param stamp 通道标识
     * @return 对应通道，不存在时返回 null
     */
    public static Channel get(String stamp) {
        Objects.requireNonNull(stamp, "stamp");

        return MAP.get(stamp);
    }

    /**
     * 仅当当前绑定的通道就是指定 channel 时移除，避免重连后旧连接清理误删新连接。
     *
     * @param stamp   通道标识
     * @param channel 待清理的通道
     */
    public static void remove(String stamp, Channel channel) {
        if (stamp == null) {
            return;
        }
        if (channel == null) {
            MAP.remove(stamp);
            return;
        }
        MAP.remove(stamp, channel);
    }

    /**
     * 移除 stamp 绑定。
     *
     * @param stamp 通道标识
     */
    public static void remove(String stamp) {
        Objects.requireNonNull(stamp, "stamp");

        MAP.remove(stamp);
    }

    /**
     * 判断指定 stamp 是否已绑定通道。
     *
     * @param stamp 通道标识
     * @return true 表示存在绑定
     */
    public static boolean has(String stamp) {
        Objects.requireNonNull(stamp, "stamp");

        return MAP.containsKey(stamp);
    }
}
