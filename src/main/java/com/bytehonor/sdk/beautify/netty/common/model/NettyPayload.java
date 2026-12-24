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
     * JSON 字符串形式的业务对象。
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
