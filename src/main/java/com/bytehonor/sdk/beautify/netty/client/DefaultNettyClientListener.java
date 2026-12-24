package com.bytehonor.sdk.beautify.netty.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 默认客户端生命周期监听器。
 * <p>
 * 仅记录连接生命周期和异常日志。
 * </p>
 *
 * 20261224
 *
 * @author lijianqiang
 *
 */
public class DefaultNettyClientListener implements NettyClientListener {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultNettyClientListener.class);

    @Override
    public void onOpen(String stamp) {
        LOG.info("Client onOpen stamp:{}", stamp);
    }

    @Override
    public void onClosed(String stamp, String msg) {
        LOG.warn("Client onClosed stamp:{}, msg:{}", stamp, msg);
    }

    @Override
    public void onError(String stamp, Throwable error) {
        LOG.error("Client onError stamp:{}, error", stamp, error);
    }
}
