package com.bytehonor.sdk.beautify.netty.common.core;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.beautify.netty.client.NettyClient;
import com.bytehonor.sdk.beautify.netty.server.NettyServer;

public class NettyBuilderStyleTest {

    /**
     * 20261224
     */
    @Test
    public void testDuplicateSubjectRejectedAtBuild() {
        NettyServer.Builder serverBuilder = NettyServer.builder(0).consumer(consumer()).consumer(consumer());
        assertThrows(IllegalStateException.class, serverBuilder::build);

        NettyClient.Builder clientBuilder = NettyClient.builder("127.0.0.1", 90).consumer(consumer())
                .consumer(consumer());
        assertThrows(IllegalStateException.class, clientBuilder::build);
    }

    /**
     * 20261224
     */
    @Test
    public void testNullConsumerRejected() {
        assertThrows(NullPointerException.class, () -> NettyServer.builder(0).consumer(null));
        assertThrows(NullPointerException.class, () -> NettyClient.builder("127.0.0.1", 90).consumer(null));
        assertThrows(NullPointerException.class,
                () -> NettyServer.builder(0).consumers(Arrays.asList(consumer(), null)));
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
