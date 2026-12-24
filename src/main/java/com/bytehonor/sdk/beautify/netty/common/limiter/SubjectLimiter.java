package com.bytehonor.sdk.beautify.netty.common.limiter;

import java.util.Objects;

/**
 * 单个 subject 的连接数量限制配置。
 *
 * @author lijianqiang
 *
 */
public class SubjectLimiter {

    private String subject;

    private int limit;

    /**
     * 创建 subject 限制配置。
     *
     * @param subject 业务主题
     * @param limit   最大数量
     * @return subject 限制配置
     */
    public static SubjectLimiter of(String subject, int limit) {
        Objects.requireNonNull(subject, "subject");
        if (limit < 0) {
            throw new IllegalArgumentException("limit must be >= 0: " + limit);
        }
        SubjectLimiter model = new SubjectLimiter();
        model.setSubject(subject);
        model.setLimit(limit);
        return model;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

}
