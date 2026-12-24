package com.bytehonor.sdk.beautify.netty.common.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

public class NettyAesByteUtilsTest {

    @Test
    public void testShortText() {
        assertRoundTrip("12312412".getBytes(StandardCharsets.UTF_8));
    }

    @Test
    public void testBlockAndLongText() {
        assertRoundTrip("1234567890123456".getBytes(StandardCharsets.UTF_8));
        assertRoundTrip("abcdefghijklmnopq".getBytes(StandardCharsets.UTF_8));
        assertRoundTrip("0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));
        assertRoundTrip("这是一段超过十六字节的中文内容用于测试加解密填充".getBytes(StandardCharsets.UTF_8));
    }

    private void assertRoundTrip(byte[] source) {
        byte[] encrypted = NettyAesByteUtils.encrypt(source);
        assertNotNull(encrypted);
        byte[] decrypted = NettyAesByteUtils.decrypt(encrypted);
        assertNotNull(decrypted);
        assertArrayEquals(source, decrypted);
    }
}
