package com.bytehonor.sdk.beautify.netty.common.core;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.beautify.netty.client.DefaultNettyClientHandler;
import com.bytehonor.sdk.beautify.netty.client.NettyClient;
import com.bytehonor.sdk.beautify.netty.server.DefaultNettyServerHandler;
import com.bytehonor.sdk.beautify.netty.server.NettyServer;

public class NettyBuilderStyleTest {

    /**
     * 20261224
     */
    @Test
    public void testServerHandlerCannotMixWithConsumer() {
        assertThrows(IllegalStateException.class, () -> NettyServer.builder(0)
                .handler(new DefaultNettyServerHandler())
                .consumer(consumer()));
    }

    /**
     * 20261224
     */
    @Test
    public void testServerConsumerCannotMixWithHandler() {
        assertThrows(IllegalStateException.class, () -> NettyServer.builder(0)
                .consumer(consumer())
                .handler(new DefaultNettyServerHandler()));
    }

    /**
     * 20261224
     */
    @Test
    public void testClientHandlerCannotMixWithListener() {
        assertThrows(IllegalStateException.class, () -> NettyClient.builder("127.0.0.1", 90)
                .handler(new DefaultNettyClientHandler())
                .listener(new com.bytehonor.sdk.beautify.netty.client.NettyClientListener() {
                }));
    }

    /**
     * 20261224
     */
    @Test
    public void testDuplicateSubjectRejectedAtBuild() {
        NettyServer.Builder builder = NettyServer.builder(0).consumer(consumer()).consumer(consumer());
        assertThrows(IllegalStateException.class, builder::build);
        NettyClient.Builder clientBuilder = NettyClient.builder("127.0.0.1", 90).consumer(consumer())
                .consumer(consumer());
        assertThrows(IllegalStateException.class, clientBuilder::build);
    }

    private NettyConsumer consumer() {
        return new AbstractNettyConsumer<String>() {
            @Override
            public Class<String> target() {
                return String.class;
            }

            @Override
            public void process(String stamp, String target) {
            }
        };
    }
}
