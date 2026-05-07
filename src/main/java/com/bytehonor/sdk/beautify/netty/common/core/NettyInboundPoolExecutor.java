package com.bytehonor.sdk.beautify.netty.common.core;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;

import com.bytehonor.sdk.beautify.netty.common.cache.StampChannelHolder;
import com.bytehonor.sdk.beautify.netty.common.task.NettyTask;
import com.bytehonor.sdk.beautify.netty.common.util.NettyChannelUtils;
import com.bytehonor.sdk.beautify.netty.common.util.NettyDataUtils;
import com.bytehonor.sdk.beautify.netty.common.util.NettyEnvUtils;

import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;

/**
 * 入站消息线程池。
 * <p>
 * Netty I/O 线程只负责接收 ByteBuf，实际协议校验、解析和业务回调在该线程池中执行。
 * </p>
 *
 * @author lijianqiang
 */
public class NettyInboundPoolExecutor {

    private static final Logger LOG = LoggerFactory.getLogger(NettyInboundPoolExecutor.class);

    private static final String NAMED = "netty-inbound-thread-";

    private final ExecutorService executor;

    private NettyInboundPoolExecutor() {
        int full = NettyEnvUtils.fullThreads();
        this.executor = Executors.newFixedThreadPool(full, new CustomizableThreadFactory(NAMED));
    }

    private static class LazyHolder {
        private static NettyInboundPoolExecutor SINGLE = new NettyInboundPoolExecutor();
    }

    private static NettyInboundPoolExecutor self() {
        return LazyHolder.SINGLE;
    }

    private void execute(NettyTask task) {
        executor.execute(task);
    }

    /**
     * 提交入站解析任务。
     * 
     * @param task 安全任务
     */
    private static void add(NettyTask task) {
        Objects.requireNonNull(task, "task");

        self().execute(task);
    }

    /**
     * 异步处理入站消息。
     *
     * @param stamp    通道标识
     * @param msg      Netty 入站对象，当前支持 ByteBuf
     * @param consumer 解析出文本后的回调
     */
    public static void onMessage(final String stamp, final Object msg, final BiConsumer<String, String> consumer) {
        add(new NettyTask() {

            @Override
            public void runInSafe() {
                doMessage(stamp, msg, consumer);
            }

        });
    }

    private static void doMessage(String stamp, Object msg, BiConsumer<String, String> consumer) {
        Objects.requireNonNull(consumer, "consumer");

        if (msg instanceof ByteBuf) {
            ByteBuf buf = (ByteBuf) msg;
            // 按 SDK 协议读取、校验并解析 data 区域，回调上层处理 NettyFrame JSON 文本。
            byte[] bytes = NettyDataUtils.readBytes(buf);
            NettyDataUtils.validate(bytes);
            String text = NettyDataUtils.parseData(bytes);
            consumer.accept(stamp, text);
        } else {
            Channel channel = StampChannelHolder.get(stamp);
            LOG.error("doMessage unknown msg:{}, stamp:{}, {}", NettyChannelUtils.remarkMsg(msg), stamp,
                    NettyChannelUtils.remarkChannel(channel));
        }
    }
}
