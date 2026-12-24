package com.bytehonor.sdk.beautify.netty.common.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class NettyMessageTest {

    @Test
    public void testHeartbeatMessage() {
        NettyMessage ping = NettyMessage.ping();
        assertEquals(NettyMessage.PING, ping.getMethod());
        NettyMessage pong = NettyMessage.pong();
        assertEquals(NettyMessage.PONG, pong.getMethod());
    }

    @Test
    public void testAbbreviateBody() {
        NettyMessage message = new NettyMessage();
        message.setBody("short");
        assertEquals("short", message.abbreviateBody());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 150; i++) {
            sb.append((char) ('a' + i % 26));
        }
        message.setBody(sb.toString());
        String abbreviated = message.abbreviateBody();
        assertTrue(abbreviated.endsWith("..."));
        assertEquals(103, abbreviated.length());
        assertEquals(sb.substring(0, 100) + "...", abbreviated);
    }
}
