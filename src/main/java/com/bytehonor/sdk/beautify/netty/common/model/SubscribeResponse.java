package com.bytehonor.sdk.beautify.netty.common.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * 单个 subject 的订阅处理结果。
 *
 * @author lijianqiang
 *
 */
public class SubscribeResponse implements Serializable {

    private static final long serialVersionUID = 7625182470937923318L;

    private String subject;

    /**
     * 已完成处理的数量。
     */
    private Integer completed;

    /**
     * 创建订阅响应。
     *
     * @param subject   订阅主题
     * @param completed 已完成处理数量
     * @return 订阅响应
     */
    public static SubscribeResponse of(String subject, Integer completed) {
        Objects.requireNonNull(subject, "subject");
        SubscribeResponse result = new SubscribeResponse();
        result.setSubject(subject);
        result.setCompleted(completed);
        return result;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Integer getCompleted() {
        return completed;
    }

    public void setCompleted(Integer completed) {
        this.completed = completed;
    }

}
