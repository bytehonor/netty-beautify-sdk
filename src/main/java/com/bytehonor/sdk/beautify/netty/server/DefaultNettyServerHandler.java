package com.bytehonor.sdk.beautify.netty.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 默认服务端回调实现。
 * <p>
 * 仅记录服务端启动状态和连接生命周期日志，业务方可继承 AbstractServerHandler 自定义处理。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class DefaultNettyServerHandler extends AbstractServerHandler {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultNettyServerHandler.class);

    @Override
    public void onStarted() {
        LOG.info("Server onStarted");
    }

    @Override
    public void onFailed(Throwable error) {
        LOG.error("Server onFailed", error);
    }

    @Override
    public void onDisconnected(String stamp) {
        LOG.warn("Server onDisconnected stamp:{}", stamp);
    }

    @Override
    public void onConnected(String stamp) {
        LOG.info("Server onConnected stamp:{}", stamp);
    }

//    @Override
//    public void onMessage(NettyMessage message) {
//        LOG.info("Server onMessage text:{}, stamp:{}", message.getText(), message.getStamp());
//    }
}
