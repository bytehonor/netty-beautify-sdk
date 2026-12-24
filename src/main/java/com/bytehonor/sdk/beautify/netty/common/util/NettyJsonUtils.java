package com.bytehonor.sdk.beautify.netty.common.util;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.beautify.netty.common.exception.NettyBeautifyException;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Jackson JSON 工具。
 * <p>
 * 统一处理对象、泛型对象的序列化/反序列化。
 * </p>
 *
 * @author lijianqiang
 *
 */
public final class NettyJsonUtils {

    private static final Logger LOG = LoggerFactory.getLogger(NettyJsonUtils.class);

    private final JsonMapper mapper;

    private NettyJsonUtils() {
        mapper = JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
    }

    private static class LazyHolder {
        private static final NettyJsonUtils SINGLE = new NettyJsonUtils();
    }

    private static NettyJsonUtils self() {
        return LazyHolder.SINGLE;
    }

    private static JsonMapper mapper() {
        return self().mapper;
    }

    /**
     * 将 JSON 文本反序列化为指定类型。
     *
     * @param json      JSON 文本
     * @param valueType 目标类型
     * @param <T>       目标类型
     * @return 目标对象
     */
    public static <T> T fromJson(String json, Class<T> valueType) {
        Objects.requireNonNull(json, "json");
        Objects.requireNonNull(valueType, "valueType");
        try {
            return mapper().readValue(json, valueType);
        } catch (Exception e) {
            LOG.error("fromJson failed, json:{}", json, e);
            throw new NettyBeautifyException("fromJson failed", e);
        }
    }

    /**
     * 使用 TypeReference 反序列化 JSON 文本。
     *
     * @param json         JSON 文本
     * @param valueTypeRef 目标类型引用
     * @param <T>          目标类型
     * @return 目标对象
     */
    public static <T> T fromJson(String json, TypeReference<T> valueTypeRef) {
        Objects.requireNonNull(json, "json");
        Objects.requireNonNull(valueTypeRef, "valueTypeRef");
        try {
            return mapper().readValue(json, valueTypeRef);
        } catch (Exception e) {
            LOG.error("fromJson failed, json:{}", json, e);
            throw new NettyBeautifyException("fromJson failed", e);
        }
    }

    /**
     * 将对象序列化为 JSON 文本。
     *
     * @param value 待序列化对象
     * @return JSON 文本
     */
    public static String toJson(Object value) {
        Objects.requireNonNull(value, "value");
        try {
            return mapper().writeValueAsString(value);
        } catch (Exception e) {
            LOG.error("toJson failed", e);
            throw new NettyBeautifyException("toJson failed", e);
        }
    }
}
