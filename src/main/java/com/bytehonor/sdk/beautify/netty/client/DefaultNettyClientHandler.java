package com.bytehonor.sdk.beautify.netty.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 默认客户端回调实现。
 * <p>
 * 仅记录连接生命周期和异常日志，业务方可继承 AbstractClientHandler 自定义处理。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class DefaultNettyClientHandler extends AbstractClientHandler {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultNettyClientHandler.class);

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
        LOG.error("Client onError error", error);
    }

}
