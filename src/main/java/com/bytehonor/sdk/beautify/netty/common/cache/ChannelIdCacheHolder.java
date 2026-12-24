package com.bytehonor.sdk.beautify.netty.common.cache;

import java.util.HashSet;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import io.netty.channel.ChannelId;

/**
 * ChannelId 集合缓存。
 * <p>
 * 用于在 subject 维度下保存多个 ChannelId。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class ChannelIdCacheHolder {

    private final ConcurrentHashMap<String, ChannelId> map;

    public ChannelIdCacheHolder() {
        this.map = new ConcurrentHashMap<String, ChannelId>();
    }

    /**
     * 添加 ChannelId。
     *
     * @param id 通道 ID
     */
    public void add(ChannelId id) {
        if (id == null) {
            return;
        }
        map.putIfAbsent(id.asLongText(), id);
    }

    /**
     * 移除 ChannelId。
     *
     * @param id 通道 ID
     */
    public void remove(ChannelId id) {
        if (id == null) {
            return;
        }
        map.remove(id.asLongText());
    }

    /**
     * 判断 ChannelId 是否存在。
     *
     * @param id 通道 ID
     * @return true 表示已存在
     */
    public boolean contains(ChannelId id) {
        if (id == null) {
            return false;
        }
        return map.containsKey(id.asLongText());
    }

    /**
     * 返回当前缓存中的 ChannelId 快照。
     *
     * @return ChannelId 集合
     */
    public Set<ChannelId> values() {
        if (map.isEmpty()) {
            return new HashSet<ChannelId>();
        }
        Set<ChannelId> list = new HashSet<ChannelId>(map.size() * 2);
        for (Entry<String, ChannelId> item : map.entrySet()) {
            list.add(item.getValue());
        }
        return list;
    }

    public int size() {
        return map.size();
    }
}
