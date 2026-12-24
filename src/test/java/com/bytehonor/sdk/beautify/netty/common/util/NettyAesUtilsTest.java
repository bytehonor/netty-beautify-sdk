package com.bytehonor.sdk.beautify.netty.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

public class NettyAesUtilsTest {

    @Test
    public void testShortText() {
        assertRoundTrip("12312412");
    }

    @Test
    public void testLongAndChineseText() {
        assertRoundTrip("0123456789abcdef");
        assertRoundTrip("0123456789abcdefg");
        assertRoundTrip("这是一段超过十六字节的中文内容用于测试加解密填充");
        assertRoundTrip("  keep spaces  ");
    }

    private void assertRoundTrip(String text) {
        String encrypted = NettyAesUtils.encrypt(text);
        assertNotNull(encrypted);
        String decrypted = NettyAesUtils.decrypt(encrypted);
        assertEquals(text, decrypted);
    }
}
