package com.bytehonor.sdk.beautify.netty.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.beautify.netty.client.NettyClient;
import com.bytehonor.sdk.beautify.netty.client.NettyClientListener;
import com.bytehonor.sdk.beautify.netty.common.core.AbstractNettyConsumer;
import com.bytehonor.sdk.beautify.netty.common.core.NettyMessageSender;
import com.bytehonor.sdk.beautify.netty.common.model.NettyPayload;
import com.bytehonor.sdk.beautify.netty.common.task.NettySleeper;

@Tag("network")
public class NettyListenerIntegrationTest {

    /**
     * 20261224
     * 验证 Listener + 显式 consumer + Builder.start() 一步式用法。
     */
    @Test
    public void testExplicitListenerAndConsumer() throws Exception {
        CountDownLatch serverReceived = new CountDownLatch(1);
        CountDownLatch clientReceived = new CountDownLatch(1);
        CountDownLatch clientOpen = new CountDownLatch(1);
        AtomicReference<String> serverMessage = new AtomicReference<String>();
        AtomicReference<String> clientMessage = new AtomicReference<String>();

        NettyServer server = NettyServer.builder(0).listener(new NettyServerListener() {
            @Override
            public void onConnected(String stamp) {
            }
        }).consumer(new AbstractNettyConsumer<String>() {
            @Override
            public Class<String> target() {
                return String.class;
            }

            @Override
            public void process(String stamp, String target) {
                serverMessage.set(target);
                serverReceived.countDown();
                NettyMessageSender.send(stamp, NettyPayload.of("hello client"));
            }
        }).start();

        int port = 0;
        for (int i = 0; i < 300; i++) {
            if (server.isStarted()) {
                port = server.getBoundPort();
                break;
            }
            NettySleeper.sleep(10L);
        }
        assertTrue(port > 0, "server port not bound");

        NettyClient client = NettyClient.builder("127.0.0.1", port).ping(100L, 300L)
                .listener(new NettyClientListener() {
                    @Override
                    public void onOpen(String stamp) {
                        clientOpen.countDown();
                        NettyMessageSender.send(stamp, NettyPayload.of("hello server"));
                    }
                }).consumer(new AbstractNettyConsumer<String>() {
                    @Override
                    public Class<String> target() {
                        return String.class;
                    }

                    @Override
                    public void process(String stamp, String target) {
                        clientMessage.set(target);
                        clientReceived.countDown();
                    }
                }).start();

        try {
            assertTrue(clientOpen.await(3, TimeUnit.SECONDS), "client not open");
            assertTrue(serverReceived.await(3, TimeUnit.SECONDS), "server not received message");
            assertTrue(clientReceived.await(3, TimeUnit.SECONDS), "client not received message");
            assertEquals("hello server", serverMessage.get());
            assertEquals("hello client", clientMessage.get());
        } finally {
            client.close();
            server.close();
        }
    }
}
