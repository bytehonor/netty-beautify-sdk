package com.bytehonor.sdk.beautify.netty.common.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class NettyFrameTest {

    @Test
    public void testHeartbeatFrame() {
        NettyFrame ping = NettyFrame.ping();
        assertEquals(NettyFrame.PING, ping.getMethod());
        NettyFrame pong = NettyFrame.pong();
        assertEquals(NettyFrame.PONG, pong.getMethod());
    }

    @Test
    public void testAbbreviateBody() {
        NettyFrame frame = new NettyFrame();
        frame.setBody("short");
        assertEquals("short", frame.abbreviateBody());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 150; i++) {
            sb.append((char) ('a' + i % 26));
        }
        frame.setBody(sb.toString());
        String abbreviated = frame.abbreviateBody();
        assertTrue(abbreviated.endsWith("..."));
        assertEquals(103, abbreviated.length());
        assertEquals(sb.substring(0, 100) + "...", abbreviated);
    }
}
