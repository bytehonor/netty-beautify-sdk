package com.bytehonor.sdk.beautify.netty.common.cache;

import java.util.stream.Stream;

import io.netty.channel.Channel;
import io.netty.channel.ChannelId;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.util.concurrent.GlobalEventExecutor;

/**
 * 全局 Channel 集合缓存。
 * <p>
 * 使用 Netty ChannelGroup 记录当前已建立的连接。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class ChannelCacheHolder {

    // 用于记录和管理所有已接入的 channel。
    private static ChannelGroup CHANNELS = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);

    public static int size() {
        return CHANNELS.size();
    }

//    public static Stream<Channel> parallelStream() {
//        return CHANNELS.parallelStream();
//    }

    public static Stream<Channel> stream() {
        return CHANNELS.stream();
    }

    /**
     * 添加通道，已存在时不重复添加。
     *
     * @param channel Netty 通道
     */
    public static void add(Channel channel) {
        if (channel == null) {
            return;
        }
        if (get(channel.id()) != null) {
            return;
        }
        CHANNELS.add(channel);
    }

    /**
     * 按 ChannelId 查找通道。
     *
     * @param id 通道 ID
     * @return 对应通道，不存在时返回 null
     */
    public static Channel get(ChannelId id) {
        if (id == null) {
            return null;
        }
        return CHANNELS.find(id);
    }

    /**
     * 从缓存中移除通道。
     *
     * @param channel Netty 通道
     */
    public static void remove(Channel channel) {
        if (channel == null) {
            return;
        }
        CHANNELS.remove(channel);
    }
}
