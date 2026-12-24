package com.bytehonor.sdk.beautify.netty.common.limiter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.beautify.netty.common.cache.ChannelCacheHolder;
import com.bytehonor.sdk.beautify.netty.common.cache.SubjectChannelCacheHolder;
import com.bytehonor.sdk.beautify.netty.common.util.NettyChannelUtils;

import io.netty.channel.Channel;
import io.netty.channel.ChannelId;

/**
 * subject 维度的连接数量限制器。
 * <p>
 * 超过 limit 时关闭多出的连接并清理 subject 映射。
 * </p>
 *
 * @author lijianqiang
 *
 */
public final class SubjectLimiterRegistry {

    private static final Logger LOG = LoggerFactory.getLogger(SubjectLimiterRegistry.class);

    private final List<SubjectLimiter> limiters;

    private SubjectLimiterRegistry() {
        this.limiters = new CopyOnWriteArrayList<SubjectLimiter>();
    }

    private static class LazyHolder {
        private static SubjectLimiterRegistry SINGLE = new SubjectLimiterRegistry();
    }

    public static SubjectLimiterRegistry self() {
        return LazyHolder.SINGLE;
    }

    /**
     * 注册一个 subject 限制配置。
     *
     * @param limiter 限制配置
     */
    public static void add(SubjectLimiter limiter) {
        Objects.requireNonNull(limiter, "limiter");
        Objects.requireNonNull(limiter.getSubject(), "subject");
        validateLimit(limiter.getLimit());
        self().limiters.add(limiter);
    }

    /**
     * 对所有已注册的限制配置执行检查。
     */
    public static void limits() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("LIST size:{}", self().limiters.size());
        }
        for (SubjectLimiter limiter : self().limiters) {
            doLimit(limiter.getSubject(), limiter.getLimit());
        }
    }

    /**
     * 对指定 subject 执行限制检查。
     *
     * @param subject 业务主题
     * @param limit   最大数量
     */
    public static void limit(String subject, int limit) {
        doLimit(subject, limit);
    }

    /**
     * 对指定限制配置执行检查。
     *
     * @param limiter 限制配置
     */
    public static void limit(SubjectLimiter limiter) {
        Objects.requireNonNull(limiter, "limiter");
        doLimit(limiter.getSubject(), limiter.getLimit());
    }

    private static void validateLimit(int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("limit must be >= 0: " + limit);
        }
    }

    private static void doLimit(String subject, int limit) {
        Objects.requireNonNull(subject, "subject");
        validateLimit(limit);

        Set<ChannelId> raw = SubjectChannelCacheHolder.list(subject);
        if (raw.isEmpty()) {
            return;
        }
        List<ChannelId> channels = new ArrayList<ChannelId>(raw);
        int size = channels.size();
        int remove = size - limit;
        if (remove < 1) {
            return;
        }
        LOG.warn("subject:{}, remove:{}, limit:{}, size:{} overlimit.", subject, remove, limit, size);
        for (int i = 0; i < remove; i++) {
            ChannelId target = channels.get(i);
            try {
                Channel channel = ChannelCacheHolder.get(target);
                if (channel != null) {
                    LOG.info("close overlimit channel, subject:{}, channel:{}", subject,
                            NettyChannelUtils.describeChannel(channel));
                    channel.close();
                }
            } catch (Exception e) {
                LOG.error("close overlimit channel error, subject:{}, channelId:{}", subject, target.asLongText(), e);
            } finally {
                SubjectChannelCacheHolder.remove(subject, target);
                Channel channel = ChannelCacheHolder.get(target);
                if (channel != null) {
                    ChannelCacheHolder.remove(channel);
                }
            }
        }
    }
}
