package com.bytehonor.sdk.beautify.netty.common.constant;

/**
 * Netty 协议、连接和默认配置常量。
 * <p>
 * 协议帧格式为：head(1) + length(4) + data(N) + check(4) + end(1)。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyConstants {

    /**
     * 默认缓存容量，用于初始化通道相关的 ConcurrentHashMap。
     */
    public static final int CAPACITY = 40960;

    /**
     * TCP 监听队列长度。
     */
    public static final int SO_BACKLOG = 1024;

    /**
     * 单连接接收缓冲区大小（字节）。
     */
    public static final int SO_RCVBUF = 1024 * 1024;

    /**
     * 单帧最大长度（字节），防止异常 length 字段导致内存问题。
     */
    public static final int MAX_FRAME_LENGTH = 16 * 1024 * 1024;

    /**
     * 协议帧起始字节，对应 ASCII 字符 '$'。
     */
    public static final byte HEAD = 0x24;
    public static final String HEAD_S = "$";

    /**
     * 协议帧结束字节，对应 ASCII 字符 '&'。
     */
    public static final byte END = 0x26;
    public static final String END_S = "#";

    /**
     * 帧头固定长度，单位：字节。
     */
    public static final int HEAD_SIZE = 1;

    /**
     * 帧尾固定长度，单位：字节。
     */
    public static final int END_SIZE = 1;

    /**
     * length 字段在协议帧中的偏移量，跳过 head 字节后开始读取。
     */
    public static final int LENGTH_FIELD_OFFSET = HEAD_SIZE;

    /**
     * length 字段固定使用 4 字节大端整数。
     */
    public static final int LENGTH_FIELD_LENGTH = 4;

    /**
     * 校验和字段固定长度，单位：字节。
     */
    public static final int CHECK_SIZE = 4;

    /**
     * ZeroPadding, java没有ZeroPadding用NoPadding代替
     */
    public static final String AES_MODE = "AES/ECB/NoPadding";

    /**
     * AES 默认密钥，当前实现中由字符串补齐到 16 字节后使用。
     */
    public static final String AES_KEY = "bytehonor_201803";

    /**
     * 默认不启用读空闲检测。
     */
    public static final int READ_IDLE_TIMEOUT_SECONDS = 0;

    /**
     * 默认不启用写空闲检测。
     */
    public static final int WRITE_IDLE_TIMEOUT_SECONDS = 0;

    /**
     * 默认 60 秒读写都空闲时触发空闲事件。
     */
    public static final int ALL_IDLE_TIMEOUT_SECONDS = 60;

    /**
     * 客户端连接超时时间，单位：毫秒。
     */
    public static final int CONNECT_TIMEOUT_MILLIS = 5000;

    /**
     * 入站解析线程池的等待队列上限。
     */
    public static final int INBOUND_QUEUE_CAPACITY = 10000;
}
