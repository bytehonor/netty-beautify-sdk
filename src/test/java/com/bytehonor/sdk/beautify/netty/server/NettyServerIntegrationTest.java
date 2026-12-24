package com.bytehonor.sdk.beautify.netty.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
public class NettyServerIntegrationTest {

    @Test
    public void testConnectAndSendMessage() throws Exception {
        CountDownLatch serverConnected = new CountDownLatch(1);
        NettyServer server = NettyServer.builder(0).listener(new NettyServerListener() {
            @Override
            public void onConnected(String stamp) {
                serverConnected.countDown();
                NettyMessageSender.send(stamp, NettyPayload.of("hello client"));
            }
        }).build();

        server.start();
        int port = 0;
        for (int i = 0; i < 300; i++) {
            if (server.isStarted()) {
                port = server.getBoundPort();
                break;
            }
            NettySleeper.sleep(10L);
        }
        assertTrue(port > 0, "server port not bound");

        CountDownLatch clientOpen = new CountDownLatch(1);
        CountDownLatch received = new CountDownLatch(1);
        AtomicReference<String> message = new AtomicReference<String>();

        NettyClient client = NettyClient.builder("127.0.0.1", port).ping(100L, 300L)
                .listener(new NettyClientListener() {
                    @Override
                    public void onOpen(String stamp) {
                        clientOpen.countDown();
                    }
                })
                .consumer(new AbstractNettyConsumer<String>() {
                    @Override
                    public Class<String> target() {
                        return String.class;
                    }

                    @Override
                    public void process(String stamp, String target) {
                        message.set(target);
                        received.countDown();
                    }
                }).build();
        try {
            client.run();
            assertTrue(serverConnected.await(3, TimeUnit.SECONDS), "server not connected");
            assertTrue(clientOpen.await(3, TimeUnit.SECONDS), "client not open");
            assertTrue(received.await(3, TimeUnit.SECONDS), "client not received message");
            assertEquals("hello client", message.get());
            assertTrue(client.isConnected());
        } finally {
            client.close();
            server.close();
        }
        assertFalse(client.isConnected());
    }
}
