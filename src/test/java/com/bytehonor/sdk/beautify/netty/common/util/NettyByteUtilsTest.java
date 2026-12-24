package com.bytehonor.sdk.beautify.netty.common.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class NettyByteUtilsTest {

    @Test
    public void testHexRoundTrip() {
        String hex = "00a98f1e";
        byte[] bytes = NettyByteUtils.hexToBytes(hex);
        assertEquals(hex, NettyByteUtils.bytesToHex(bytes));
        assertEquals("00", NettyByteUtils.bytesToHex(new byte[] { 0 }));
        assertEquals("ff", NettyByteUtils.bytesToHex(new byte[] { (byte) 0xFF }));
    }

    @Test
    public void testHexInvalid() {
        assertThrows(IllegalArgumentException.class, () -> NettyByteUtils.hexToBytes("abc"));
        assertThrows(IllegalArgumentException.class, () -> NettyByteUtils.hexToBytes("zz"));
    }

    @Test
    public void testIntBytes() {
        for (int value : new int[] { 0, 1, 255, 256, 65535, Integer.MAX_VALUE, -1 }) {
            byte[] bytes = NettyByteUtils.intToBytes(value);
            assertEquals(value, NettyByteUtils.bytesToInt(bytes));
        }
        assertArrayEquals(new byte[] { 0, 0, 0, 1 }, NettyByteUtils.intToBytes(1));
        assertEquals(1, NettyByteUtils.bytesToInt(new byte[] { 1 }));
    }

    @Test
    public void testSumBytes() {
        assertEquals(510, NettyByteUtils.sumBytes(new byte[] { (byte) 0xFF, (byte) 0xFF }));
    }
}
