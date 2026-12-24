package com.bytehonor.sdk.beautify.netty.common.model;

import java.io.Serializable;

import com.bytehonor.sdk.beautify.netty.common.constant.NettyConstants;
import com.bytehonor.sdk.beautify.netty.common.util.NettyEnvUtils;

/**
 * Netty 客户端配置。
 * <p>
 * 包含连接地址、线程数、连接超时、心跳间隔和空闲检测等参数。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyClientConfig implements Serializable {

    private static final long serialVersionUID = 1158507238071086040L;

    private String host;

    /**
     * 服务端端口。
     */
    private int port;

    /**
     * 客户端 EventLoop 线程数。
     */
    private int clientThreads;

    /**
     * 连接超时时间，单位：毫秒。
     */
    private int connectTimeoutMillis;

    /**
     * 首次发送 ping 的延迟时间，单位：毫秒。
     */
    private long pingDelayMillis;

    /**
     * 连续发送 ping 的间隔时间，单位：毫秒。
     */
    private long pingIntervalMillis;

    /**
     * 读空闲检测时间，单位：秒。
     */
    private int readIdleSeconds;

    /**
     * 写空闲检测时间，单位：秒。
     */
    private int writeIdleSeconds;

    /**
     * 读写均空闲检测时间，单位：秒。
     */
    private int allIdleSeconds;

    public NettyClientConfig() {
        this.host = "127.0.0.1";
        this.port = 85;
        this.clientThreads = NettyEnvUtils.halfThreads();
        this.connectTimeoutMillis = NettyConstants.CONNECT_TIMEOUT_MILLIS;
        this.pingDelayMillis = 1000L * 15;
        this.pingIntervalMillis = 1000L * 45;
        this.readIdleSeconds = NettyConstants.READ_IDLE_TIMEOUT_SECONDS;
        this.writeIdleSeconds = NettyConstants.WRITE_IDLE_TIMEOUT_SECONDS;
        this.allIdleSeconds = NettyConstants.ALL_IDLE_TIMEOUT_SECONDS;
    }

    /**
     * 使用指定服务端地址创建客户端配置。
     *
     * @param host 服务端地址
     * @param port 服务端端口
     * @return 客户端配置
     */
    public static NettyClientConfig of(String host, int port) {
        NettyClientConfig config = new NettyClientConfig();
        config.setHost(host);
        config.setPort(port);
        return config;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public int getClientThreads() {
        return clientThreads;
    }

    public void setClientThreads(int clientThreads) {
        this.clientThreads = clientThreads;
    }

    public int getConnectTimeoutMillis() {
        return connectTimeoutMillis;
    }

    public void setConnectTimeoutMillis(int connectTimeoutMillis) {
        this.connectTimeoutMillis = connectTimeoutMillis;
    }

    public long getPingDelayMillis() {
        return pingDelayMillis;
    }

    public void setPingDelayMillis(long pingDelayMillis) {
        this.pingDelayMillis = pingDelayMillis;
    }

    public long getPingIntervalMillis() {
        return pingIntervalMillis;
    }

    public void setPingIntervalMillis(long pingIntervalMillis) {
        this.pingIntervalMillis = pingIntervalMillis;
    }

    public int getReadIdleSeconds() {
        return readIdleSeconds;
    }

    public void setReadIdleSeconds(int readIdleSeconds) {
        this.readIdleSeconds = readIdleSeconds;
    }

    public int getWriteIdleSeconds() {
        return writeIdleSeconds;
    }

    public void setWriteIdleSeconds(int writeIdleSeconds) {
        this.writeIdleSeconds = writeIdleSeconds;
    }

    public int getAllIdleSeconds() {
        return allIdleSeconds;
    }

    public void setAllIdleSeconds(int allIdleSeconds) {
        this.allIdleSeconds = allIdleSeconds;
    }

}
