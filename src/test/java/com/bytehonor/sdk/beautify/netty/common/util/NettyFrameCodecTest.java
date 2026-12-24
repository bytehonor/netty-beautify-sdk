package com.bytehonor.sdk.beautify.netty.common.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.beautify.netty.common.constant.NettyConstants;
import com.bytehonor.sdk.beautify.netty.common.exception.NettyBeautifyException;

public class NettyFrameCodecTest {

    @Test
    public void testBuildAndParseUtf8() {
        String text = "hello 世界, hello world";
        byte[] bytes = NettyFrameCodec.build(text);
        NettyFrameCodec.validate(bytes);

        assertEquals(NettyFrameCodec.totalSizeFromData(text.getBytes(StandardCharsets.UTF_8).length), bytes.length);
        assertEquals(text, NettyFrameCodec.parseData(bytes));
        assertArrayEquals(NettyConstants.HEAD_S.getBytes(StandardCharsets.UTF_8), new byte[] { bytes[0] });
        assertEquals(NettyConstants.END, bytes[bytes.length - 1]);
    }

    @Test
    public void testBuildEmptyData() {
        byte[] bytes = NettyFrameCodec.build("");
        NettyFrameCodec.validate(bytes);
        assertEquals("", NettyFrameCodec.parseData(bytes));
        assertEquals(10, bytes.length);
    }

    @Test
    public void testInvalidHead() {
        byte[] bytes = NettyFrameCodec.build("data");
        bytes[0] = 0x00;
        assertThrows(NettyBeautifyException.class, () -> NettyFrameCodec.validate(bytes));
    }

    @Test
    public void testInvalidEnd() {
        byte[] bytes = NettyFrameCodec.build("data");
        bytes[bytes.length - 1] = 0x00;
        assertThrows(NettyBeautifyException.class, () -> NettyFrameCodec.validate(bytes));
    }

    @Test
    public void testInvalidLength() {
        byte[] bytes = NettyFrameCodec.build("data");
        bytes[4] = (byte) (bytes[4] + 1);
        assertThrows(NettyBeautifyException.class, () -> NettyFrameCodec.validate(bytes));
    }

    @Test
    public void testInvalidCheck() {
        byte[] bytes = NettyFrameCodec.build("data");
        bytes[bytes.length - 2] = (byte) (bytes[bytes.length - 2] + 1);
        assertThrows(NettyBeautifyException.class, () -> NettyFrameCodec.validate(bytes));
    }

    @Test
    public void testTooShort() {
        assertThrows(NettyBeautifyException.class, () -> NettyFrameCodec.validate(new byte[4]));
    }

    @Test
    public void testLargePayload() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 12000; i++) {
            sb.append("hello world,");
        }
        String full = sb.toString();
        byte[] bytes = NettyFrameCodec.build(full);
        NettyFrameCodec.validate(bytes);
        assertEquals(full, NettyFrameCodec.parseData(bytes));
        assertTrue(bytes.length > 12000 * 10);
    }
}
