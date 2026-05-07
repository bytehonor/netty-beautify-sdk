package com.bytehonor.sdk.beautify.netty.common.cache;

import java.util.HashSet;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import io.netty.channel.ChannelId;

/**
 * subject 到 ChannelId 集合的全局映射缓存。
 * <p>
 * 用于记录某个业务主题当前关联的连接。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class SubjectChannelCacheHolder {

    private static int CAPACITY = 1024;

    /**
     * key 为 subject，value 为该 subject 下的 ChannelId 集合。
     */
    private static final ConcurrentHashMap<String, ChannelIdCacheHolder> MAP = new ConcurrentHashMap<String, ChannelIdCacheHolder>(
            CAPACITY);

    public static int size() {
        return MAP.size();
    }

    /**
     * 判断 subject 下是否包含指定 ChannelId。
     *
     * @param subject   业务主题
     * @param channelId 通道 ID
     * @return true 表示已存在
     */
    public static boolean exists(String subject, ChannelId channelId) {
        if (isEmpty(subject) || channelId == null) {
            return false;
        }
        ChannelIdCacheHolder holder = MAP.get(subject);
        if (holder == null) {
            return false;
        }
        return holder.contains(channelId);
    }

    /**
     * 添加 subject 和 ChannelId 关系。
     *
     * @param subject   业务主题
     * @param channelId 通道 ID
     */
    public static synchronized void put(String subject, ChannelId channelId) {
        if (exists(subject, channelId)) {
            return;
        }

        ChannelIdCacheHolder holder = MAP.get(subject);
        if (holder == null) {
            holder = new ChannelIdCacheHolder();
            MAP.put(subject, holder);
        }
        holder.add(channelId);
    }

    /**
     * 列出 subject 下的所有 ChannelId。
     *
     * @param subject 业务主题
     * @return ChannelId 集合，不存在时返回空集合
     */
    public static Set<ChannelId> list(String subject) {
        if (isEmpty(subject)) {
            return new HashSet<ChannelId>();
        }
        ChannelIdCacheHolder holder = MAP.get(subject);
        if (holder == null) {
            return new HashSet<ChannelId>();
        }
        return holder.values();
    }

    /**
     * 移除 subject 和 ChannelId 关系。
     *
     * @param subject   业务主题
     * @param channelId 通道 ID
     */
    public static void remove(String subject, ChannelId channelId) {
        if (isEmpty(subject)) {
            return;
        }

        ChannelIdCacheHolder holder = MAP.get(subject);
        if (holder == null) {
            return;
        }
        holder.remove(channelId);
    }

    private static boolean isEmpty(String str) {
        return (str == null || str.isEmpty());
    }

    public static Set<Entry<String, ChannelIdCacheHolder>> entrySet() {
        return MAP.entrySet();
    }
}
