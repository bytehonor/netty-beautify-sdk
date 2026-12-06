package com.bytehonor.sdk.beautify.netty.common.model;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

@Deprecated
public class NettyConfigBuilderTest {

    @Test
    public void test() {
        NettyConfigBuilder builder = NettyConfigBuilder.server(81);
        NettyClientConfig config = builder.ssl(true, false, "123456").clients(1, 0).build();

        assertTrue(1 == config.getClientThreads(), "test");
    }
}
