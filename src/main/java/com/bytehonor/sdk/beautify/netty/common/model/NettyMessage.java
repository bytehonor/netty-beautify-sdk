package com.bytehonor.sdk.beautify.netty.common.model;

import java.io.Serializable;

/**
 * 入站消息上下文。
 * <p>
 * stamp 用于定位连接通道，text 保存 NettyFrame 的 JSON 文本。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyMessage implements Serializable {

    private static final long serialVersionUID = 8180230166940765694L;

    private String stamp;

    /**
     * NettyFrame
     */
    private String text;

    /**
     * 创建入站消息对象。
     *
     * @param stamp 通道标识
     * @param text  NettyFrame 的 JSON 文本
     * @return 入站消息
     */
    public static NettyMessage of(String stamp, String text) {
        NettyMessage model = new NettyMessage();
        model.setStamp(stamp);
        model.setText(text);
        return model;
    }

    public String getStamp() {
        return stamp;
    }

    public void setStamp(String stamp) {
        this.stamp = stamp;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

}
