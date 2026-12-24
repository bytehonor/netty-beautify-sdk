package com.bytehonor.sdk.beautify.netty.common.core;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;

import com.bytehonor.sdk.beautify.netty.common.cache.StampChannelHolder;
import com.bytehonor.sdk.beautify.netty.common.constant.NettyConstants;
import com.bytehonor.sdk.beautify.netty.common.task.NettyTask;
import com.bytehonor.sdk.beautify.netty.common.util.NettyChannelUtils;
import com.bytehonor.sdk.beautify.netty.common.util.NettyEnvUtils;
import com.bytehonor.sdk.beautify.netty.common.util.NettyFrameCodec;

import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.util.ReferenceCountUtil;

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
        int full = Math.max(1, NettyEnvUtils.fullThreads());
        CustomizableThreadFactory factory = new CustomizableThreadFactory(NAMED);
        factory.setDaemon(true);
        this.executor = new ThreadPoolExecutor(full, full, 0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<Runnable>(NettyConstants.INBOUND_QUEUE_CAPACITY), factory,
                new ThreadPoolExecutor.AbortPolicy());
    }

    private static class LazyHolder {
        private static final NettyInboundPoolExecutor SINGLE = new NettyInboundPoolExecutor();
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
     * 异步处理入站消息。线程池拒绝时主动释放 ByteBuf，避免引用计数泄漏。
     *
     * @param stamp    通道标识
     * @param msg      Netty 入站对象，当前支持 ByteBuf
     * @param consumer 解析出文本后的回调
     */
    public static void onMessage(final String stamp, final Object msg, final BiConsumer<String, String> consumer) {
        Objects.requireNonNull(consumer, "consumer");
        try {
            add(new NettyTask() {
                @Override
                public void runInSafe() {
                    doMessage(stamp, msg, consumer);
                }
            });
        } catch (RejectedExecutionException e) {
            LOG.error("inbound queue full, reject message, stamp:{}", stamp, e);
            ReferenceCountUtil.release(msg);
        }
    }

    private static void doMessage(String stamp, Object msg, BiConsumer<String, String> consumer) {
        if (msg instanceof ByteBuf) {
            ByteBuf buf = (ByteBuf) msg;
            byte[] bytes = NettyFrameCodec.readBytes(buf);
            NettyFrameCodec.validate(bytes);
            String text = NettyFrameCodec.parseData(bytes);
            consumer.accept(stamp, text);
        } else {
            try {
                Channel channel = StampChannelHolder.get(stamp);
                LOG.error("doMessage unknown msg:{}, stamp:{}, {}", NettyChannelUtils.describeMessage(msg), stamp,
                        NettyChannelUtils.describeChannel(channel));
            } finally {
                ReferenceCountUtil.release(msg);
            }
        }
    }

    /**
     * 关闭全局入站线程池。
     */
    public static void shutdown() {
        self().executor.shutdownNow();
    }
}
