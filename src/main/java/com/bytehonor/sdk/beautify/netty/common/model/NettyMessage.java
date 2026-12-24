package com.bytehonor.sdk.beautify.netty.common.model;

import java.io.Serializable;
import java.util.Objects;

import com.bytehonor.sdk.beautify.netty.common.util.NettyJsonUtils;

/**
 * SDK 逻辑消息（method + subject + body），序列化为 JSON 文本后通过协议帧传输。
 * <p>
 * method 表示帧类型，subject 表示业务载荷类型，body 保存实际 JSON 文本。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyMessage implements Serializable {

    private static final long serialVersionUID = 2699241336868045496L;

    public static final String PING = "ping";

    public static final String PONG = "pong";

    /**
     * 业务消息帧类型。
     */
    public static final String PAYLOAD = "payload";

    /**
     * ping, pong, payload
     */
    private String method;

    private String subject;

    /**
     * JSON 字符串形式的载荷内容。
     */
    private String body;

    /**
     * 从 JSON 文本还原 NettyMessage。
     *
     * @param json NettyMessage 的 JSON 文本
     * @return 反序列化后的消息帧
     */
    public static NettyMessage fromJson(String json) {
        Objects.requireNonNull(json, "json");
        return NettyJsonUtils.fromJson(json, NettyMessage.class);
    }

    /**
     * 创建 ping 心跳帧，body 使用当前时间戳字符串。
     *
     * @return ping 消息帧
     */
    public static NettyMessage ping() {
        NettyMessage model = new NettyMessage();
        model.setMethod(PING);
        model.setSubject(Long.class.getName());
        model.setBody(String.valueOf(System.currentTimeMillis()));
        return model;
    }

    /**
     * 创建 pong 心跳响应帧，body 使用当前时间戳字符串。
     *
     * @return pong 消息帧
     */
    public static NettyMessage pong() {
        NettyMessage model = new NettyMessage();
        model.setMethod(PONG);
        model.setSubject(Long.class.getName());
        model.setBody(String.valueOf(System.currentTimeMillis()));
        return model;
    }

    /**
     * 将业务载荷包装成 payload 消息帧。
     *
     * @param payload 业务载荷
     * @return payload 消息帧
     */
    public static NettyMessage payload(NettyPayload payload) {
        Objects.requireNonNull(payload, "payload");

        NettyMessage model = new NettyMessage();
        model.setMethod(PAYLOAD);
        model.setSubject(payload.getSubject());
        model.setBody(payload.getBody());
        return model;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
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

    /**
     * 返回用于日志输出的 body 摘要，避免完整输出过长内容。
     *
     * @return 日志友好的 body 文本
     */
    public String abbreviateBody() {
        if (body == null || body.isEmpty()) {
            return "";
        }
        return body.length() > 100 ? body.substring(0, 100) + "..." : body;
    }

    /**
     * 兼容旧方法名。
     *
     * @return 日志友好的 body 文本
     */
    @Deprecated
    public String beautifyBody() {
        return abbreviateBody();
    }

    @Override
    public String toString() {
        return NettyJsonUtils.toJson(this);
    }

}
