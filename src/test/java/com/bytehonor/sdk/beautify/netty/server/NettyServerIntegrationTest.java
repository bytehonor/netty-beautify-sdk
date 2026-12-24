package com.bytehonor.sdk.beautify.netty.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.beautify.netty.client.AbstractClientHandler;
import com.bytehonor.sdk.beautify.netty.client.NettyClient;
import com.bytehonor.sdk.beautify.netty.common.core.AbstractNettyConsumer;
import com.bytehonor.sdk.beautify.netty.common.core.NettyMessageSender;
import com.bytehonor.sdk.beautify.netty.common.model.NettyPayload;
import com.bytehonor.sdk.beautify.netty.common.task.NettySleeper;

@Tag("network")
public class NettyServerIntegrationTest {

    private static final Logger LOG = LoggerFactory.getLogger(NettyServerIntegrationTest.class);

    @Test
    public void testConnectAndSendMessage() throws Exception {
        CountDownLatch serverConnected = new CountDownLatch(1);
        NettyServer server = NettyServer.builder(0).handler(new AbstractServerHandler() {
            @Override
            public void onStarted() {
                LOG.info("server started");
            }

            @Override
            public void onFailed(Throwable error) {
                LOG.error("server failed", error);
            }

            @Override
            public void onConnected(String stamp) {
                serverConnected.countDown();
                NettyMessageSender.send(stamp, NettyPayload.of("hello client"));
            }

            @Override
            public void onDisconnected(String stamp) {
                LOG.info("server disconnected, stamp:{}", stamp);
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

        AbstractClientHandler clientHandler = new AbstractClientHandler() {
            @Override
            public void onOpen(String stamp) {
                clientOpen.countDown();
            }

            @Override
            public void onClosed(String stamp, String msg) {
                LOG.info("client closed, stamp:{}, msg:{}", stamp, msg);
            }

            @Override
            public void onError(String stamp, Throwable error) {
                LOG.error("client error, stamp:{}", stamp, error);
            }
        };
        clientHandler.addConsumer(new AbstractNettyConsumer<String>() {
            @Override
            public Class<String> target() {
                return String.class;
            }

            @Override
            public void process(String stamp, String target) {
                message.set(target);
                received.countDown();
            }
        });

        NettyClient client = NettyClient.builder("127.0.0.1", port).ping(100L, 300L).handler(clientHandler).build();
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
