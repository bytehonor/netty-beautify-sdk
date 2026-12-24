package com.bytehonor.sdk.beautify.netty.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 默认服务端生命周期监听器。
 * <p>
 * 仅记录服务端启动状态和连接生命周期日志。
 * </p>
 *
 * 20261224
 *
 * @author lijianqiang
 *
 */
public class DefaultNettyServerListener implements NettyServerListener {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultNettyServerListener.class);

    @Override
    public void onStarted() {
        LOG.info("Server onStarted");
    }

    @Override
    public void onFailed(Throwable error) {
        LOG.error("Server onFailed", error);
    }

    @Override
    public void onConnected(String stamp) {
        LOG.info("Server onConnected stamp:{}", stamp);
    }

    @Override
    public void onDisconnected(String stamp) {
        LOG.warn("Server onDisconnected stamp:{}", stamp);
    }
}
