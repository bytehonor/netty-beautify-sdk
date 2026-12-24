package com.bytehonor.sdk.beautify.netty.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class NettyEnvUtilsTest {

    @Test
    public void test() {
        String ip = NettyEnvUtils.localIp();
        assertNotNull(ip);
        assertTrue(ip.isEmpty() == false);
        assertEquals(ip + ":85", NettyEnvUtils.whoAmI(85));
        assertTrue(NettyEnvUtils.fullThreads() >= 1);
        assertTrue(NettyEnvUtils.halfThreads() >= 1);
    }
}
