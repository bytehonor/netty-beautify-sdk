package com.bytehonor.sdk.beautify.netty.common.model;

import java.io.Serializable;

import com.bytehonor.sdk.beautify.netty.common.constant.NettyConstants;
import com.bytehonor.sdk.beautify.netty.common.util.NettyEnvUtils;

/**
 * Netty 服务端配置。
 * <p>
 * 包含监听端口、SSL、空闲检测和 boss/worker 线程数等参数。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyServerConfig implements Serializable {

    private static final long serialVersionUID = 1158507238071086040L;

    private int port;

    /**
     * 是否启用 SSL。
     */
    private boolean ssl;

    /**
     * 是否使用 JDK SSLEngine 方式创建 SSL handler。
     */
    private boolean sslEngine;

    /**
     * 读取 JKS 证书时使用的密码。
     */
    private String sslPassword;

    // idle
    /**
     * 读空闲触发时间，单位：秒。
     */
    private int readIdleSeconds;

    /**
     * 写空闲触发时间，单位：秒。
     */
    private int writIdleSeconds;

    /**
     * 读写均空闲触发时间，单位：秒。
     */
    private int allIdleSeconds;

    // Threads
    /**
     * bossGroup 线程数，负责接收连接。
     */
    private int bossThreads;

    /**
     * workerGroup 线程数，负责连接上的读写事件。
     */
    private int workThreads;

    public NettyServerConfig() {
        this.port = 85;
        this.ssl = false;
        this.sslEngine = false;
        this.sslPassword = NettyConstants.SSL_PASSWORD;
        this.readIdleSeconds = NettyConstants.READ_IDLE_TIMEOUT_SECONDS;
        this.writIdleSeconds = NettyConstants.WRITE_IDLE_TIMEOUT_SECONDS;
        this.allIdleSeconds = NettyConstants.ALL_IDLE_TIMEOUT_SECONDS;
        this.bossThreads = 1;
        this.workThreads = NettyEnvUtils.halfThreads();
    }

    /**
     * 使用指定端口创建服务端配置。
     *
     * @param port 监听端口
     * @return 服务端配置
     */
    public static NettyServerConfig of(int port) {
        NettyServerConfig model = new NettyServerConfig();
        model.setPort(port);
        return model;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public boolean isSsl() {
        return ssl;
    }

    public void setSsl(boolean ssl) {
        this.ssl = ssl;
    }

    public boolean isSslEngine() {
        return sslEngine;
    }

    public void setSslEngine(boolean sslEngine) {
        this.sslEngine = sslEngine;
    }

    public String getSslPassword() {
        return sslPassword;
    }

    public void setSslPassword(String sslPassword) {
        this.sslPassword = sslPassword;
    }

    public int getReadIdleSeconds() {
        return readIdleSeconds;
    }

    public void setReadIdleSeconds(int readIdleSeconds) {
        this.readIdleSeconds = readIdleSeconds;
    }

    public int getWritIdleSeconds() {
        return writIdleSeconds;
    }

    public void setWritIdleSeconds(int writIdleSeconds) {
        this.writIdleSeconds = writIdleSeconds;
    }

    public int getAllIdleSeconds() {
        return allIdleSeconds;
    }

    public void setAllIdleSeconds(int allIdleSeconds) {
        this.allIdleSeconds = allIdleSeconds;
    }

    public int getBossThreads() {
        return bossThreads;
    }

    public void setBossThreads(int bossThreads) {
        this.bossThreads = bossThreads;
    }

    public int getWorkThreads() {
        return workThreads;
    }

    public void setWorkThreads(int workThreads) {
        this.workThreads = workThreads;
    }

}
