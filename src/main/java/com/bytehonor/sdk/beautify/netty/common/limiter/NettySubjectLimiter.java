package com.bytehonor.sdk.beautify.netty.common.limiter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;

import com.bytehonor.sdk.beautify.netty.common.cache.SubjectChannelCacheHolder;

import io.netty.channel.ChannelId;

/**
 * subject 维度的连接数量限制器。
 * <p>
 * 当前实现会计算超限目标并记录日志，实际关闭连接的逻辑仍保持注释状态。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettySubjectLimiter {

    private static final Logger LOG = LoggerFactory.getLogger(NettySubjectLimiter.class);

    private static final List<SubjectLimiter> LIST = new ArrayList<SubjectLimiter>();

    /**
     * 注册一个 subject 限制配置。
     *
     * @param limiter 限制配置
     */
    public static void add(SubjectLimiter limiter) {
        Objects.requireNonNull(limiter, "limiter");
        Objects.requireNonNull(limiter.getSubject(), "subject");
        LIST.add(limiter);
    }

    /**
     * 对所有已注册的限制配置执行检查。
     */
    public static void limits() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("LIST size:{}", LIST.size());
        }
        for (SubjectLimiter limiter : LIST) {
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

    private static void doLimit(String subject, int limit) {
        Objects.requireNonNull(subject, "subject");

        Set<ChannelId> raw = SubjectChannelCacheHolder.list(subject);
        if (CollectionUtils.isEmpty(raw)) {
            return;
        }
        List<ChannelId> channels = new ArrayList<ChannelId>(raw);
        int size = channels.size();
        int remove = size - limit;
        if (remove < 1) {
            return;
        }
        LOG.warn("subject:{}, remove:{}, limit:{}, size:{} overlimit.", subject, remove, limit, size);

        List<ChannelId> targets = new ArrayList<ChannelId>();
        for (int i = 0; i < remove; i++) {
            targets.add(channels.get(i));
        }
//        for (ChannelId target : targets) {
//            try {
//                Channel last = ChannelCacheManager.getChannel(target);
//                if (last != null) {
//                    last.close();
//                }
//                SubjectChannelCacheHolder.remove(subject, target);
//            } catch (Exception e) {
//                LOG.error("error", e);
//            }
//        }
    }
}
