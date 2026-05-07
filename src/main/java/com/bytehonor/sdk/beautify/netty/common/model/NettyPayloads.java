package com.bytehonor.sdk.beautify.netty.common.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.util.CollectionUtils;

import com.bytehonor.sdk.beautify.netty.common.util.NettyJsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;

/**
 * 多个同类型业务对象的传输载荷。
 * <p>
 * subject 取列表首个元素的类型全限定名，body 保存整个列表的 JSON 文本。
 * </p>
 * 
 * @author lijianqiang
 *
 */
public class NettyPayloads implements Serializable {

    private static final long serialVersionUID = 2699241336868045496L;

    /**
     * Body Object的Clazz全名就是subject
     */
    private String subject;

    /**
     * JSON 字符串形式的业务对象列表。
     */
    private String body;

    /**
     * 从 JSON 文本还原 NettyPayloads。
     *
     * @param json NettyPayloads 的 JSON 文本
     * @return 反序列化后的多对象载荷
     */
    public static NettyPayloads fromJson(String json) {
        Objects.requireNonNull(json, "json");
        return NettyJsonUtils.fromJson(json, NettyPayloads.class);
    }

    /**
     * 将单个对象按列表载荷格式包装。
     *
     * @param obj 待包装对象
     * @param <T> 对象类型
     * @return 只包含一个元素的多对象载荷
     */
    public static <T> NettyPayloads fromOne(T obj) {
        Objects.requireNonNull(obj, "obj");

        ArrayList<T> list = new ArrayList<T>();
        list.add(obj);
        return fromList(list);
    }

    /**
     * 将非空列表包装为载荷，列表元素应为同一类型。
     *
     * @param list 待包装列表
     * @param <T>  元素类型
     * @return 多对象载荷
     */
    public static <T> NettyPayloads fromList(List<T> list) {
        Objects.requireNonNull(list, "list");
        if (CollectionUtils.isEmpty(list)) {
            throw new RuntimeException("list cannot be empty");
        }

        NettyPayloads model = new NettyPayloads();
        model.setSubject(list.get(0).getClass().getName());
        model.setBody(NettyJsonUtils.toJson(list));
        return model;
    }

    /**
     * 使用 TypeReference 反序列化列表，适用于调用方需要保留泛型信息的场景。
     *
     * @param valueTypeRef 列表类型引用
     * @param <T>          元素类型
     * @return 反序列化后的列表
     */
    public <T> List<T> list(TypeReference<List<T>> valueTypeRef) {
        Objects.requireNonNull(valueTypeRef, "valueTypeRef");
        try {
            return NettyJsonUtils.fromJson(this.body, valueTypeRef);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 按元素类型反序列化列表，并校验 subject 与目标类型一致。
     *
     * @param valueType 元素类型
     * @param <T>       元素类型
     * @return 反序列化后的列表
     */
    public <T> List<T> list(Class<T> valueType) {
        Objects.requireNonNull(valueType, "valueType");
        if (valueType.getName().equals(this.subject) == false) {
            throw new RuntimeException(this.subject);
        }
        try {
            return NettyJsonUtils.fromListJson(this.body, valueType);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 取列表载荷中的第一个元素。
     *
     * @param valueType 元素类型
     * @param <T>       元素类型
     * @return 第一个业务对象
     */
    public <T> T one(Class<T> valueType) {
        Objects.requireNonNull(valueType, "valueType");
        List<T> list = this.list(valueType);
        if (CollectionUtils.isEmpty(list)) {
            throw new RuntimeException(this.subject);
        }
        return list.get(0);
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
