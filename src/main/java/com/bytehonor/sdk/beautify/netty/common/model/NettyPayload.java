package com.bytehonor.sdk.beautify.netty.common.model;

import java.io.Serializable;
import java.util.Objects;

import com.bytehonor.sdk.beautify.netty.common.exception.NettyBeautifyException;
import com.bytehonor.sdk.beautify.netty.common.util.NettyJsonUtils;

/**
 * 单个业务对象的传输载荷。
 * <p>
 * subject 保存对象类型全限定名，body 保存对象序列化后的 JSON 文本。
 * </p>
 * <p>
 * 设计约定：{@code body} 为不透明文本，默认保存业务对象的 JSON 文本；SDK 不对其内容做编码假设，
 * 以保留对压缩、加密、Base64 等后续扩展的承载能力。若未来引入这类编码，应在消息信封层增加标记字段
 * 并由消费端解码，而不是把 {@code body} 改为对象类型。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyPayload implements Serializable {

    private static final long serialVersionUID = 2699241336868045496L;

    /**
     * Body Object的Clazz全名就是subject
     */
    private String subject;

    /**
     * 不透明文本，默认是业务对象的 JSON 文本，SDK 不假设其编码格式。
     */
    private String body;

    /**
     * 使用指定 subject 和 JSON body 创建载荷。
     *
     * @param subject 业务对象类型全限定名
     * @param body    业务对象 JSON 文本
     * @return 业务载荷
     */
    public static NettyPayload of(String subject, String body) {
        Objects.requireNonNull(subject, "subject");
        Objects.requireNonNull(body, "body");

        NettyPayload model = new NettyPayload();
        model.setSubject(subject);
        model.setBody(body);
        return model;
    }

    /**
     * 将可序列化对象包装为载荷，subject 使用对象运行时类型全限定名。
     *
     * @param obj 待发送的业务对象
     * @param <T> 业务对象类型
     * @return 业务载荷
     */
    public static <T extends Serializable> NettyPayload of(T obj) {
        Objects.requireNonNull(obj, "obj");
        return of(obj.getClass().getName(), NettyJsonUtils.toJson(obj));
    }

    /**
     * 将 body 反序列化为指定类型，并校验 subject 与目标类型一致。
     *
     * @param valueType 目标类型
     * @param <T>       目标类型
     * @return 反序列化后的业务对象
     */
    public <T> T toObject(Class<T> valueType) {
        Objects.requireNonNull(valueType, "valueType");
        if (Objects.equals(subject, valueType.getName()) == false) {
            throw new NettyBeautifyException("subject not match: " + subject + " != " + valueType.getName());
        }
        return NettyJsonUtils.fromJson(body, valueType);
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    @Override
    public String toString() {
        return NettyJsonUtils.toJson(this);
    }

}
