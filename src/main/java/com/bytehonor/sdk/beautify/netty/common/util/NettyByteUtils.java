package com.bytehonor.sdk.beautify.netty.common.util;

import java.util.Objects;

/**
 * 字节转换工具。
 * <p>
 * 提供十六进制、整数大端字节、累加和和数组复制等基础能力。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyByteUtils {

    private static final char[] HEX_DIGITS = "0123456789abcdef".toCharArray();

    /**
     * 将字节数组转换为连续小写十六进制字符串。
     *
     * @param bytes 字节数组
     * @return 十六进制字符串
     */
    public static String bytesToHex(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");

        if (bytes.length == 0) {
            return "";
        }
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = HEX_DIGITS[v >>> 4];
            out[i * 2 + 1] = HEX_DIGITS[v & 0x0F];
        }
        return new String(out);
    }

    /**
     * 将单个字节转换为两位小写十六进制字符串。
     *
     * @param value 字节
     * @return 两位十六进制字符串
     */
    public static String byteToHex(byte value) {
        int v = value & 0xFF;
        return new String(new char[] { HEX_DIGITS[v >>> 4], HEX_DIGITS[v & 0x0F] });
    }

    /**
     * 将十六进制字符串转换为字节数组。
     *
     * @param hexStr 十六进制字符串
     * @return 字节数组
     */
    public static byte[] hexToBytes(String hexStr) {
        Objects.requireNonNull(hexStr, "hexStr");

        if (hexStr.isEmpty()) {
            return new byte[0];
        }
        if ((hexStr.length() & 1) != 0) {
            throw new IllegalArgumentException("hexStr length must be even: " + hexStr.length());
        }
        int length = hexStr.length() / 2;
        byte[] data = new byte[length];
        for (int i = 0; i < length; i++) {
            int high = Character.digit(hexStr.charAt(i * 2), 16);
            int low = Character.digit(hexStr.charAt(i * 2 + 1), 16);
            if (high < 0 || low < 0) {
                throw new IllegalArgumentException("invalid hex char in:" + hexStr);
            }
            data[i] = (byte) ((high << 4) | low);
        }
        return data;
    }

    /**
     * 按无符号字节值计算累加和。
     *
     * @param bytes 字节数组
     * @return 累加和
     */
    public static int sumBytes(byte[] bytes) {
        int sum = 0;
        for (int i = 0; i < bytes.length; i++) {
            sum += bytes[i] & 0xFF;
        }
        return sum;
    }

    /**
     * 将整数转换为 4 字节大端数组。
     *
     * @param value 整数
     * @return 4 字节大端数组
     */
    public static byte[] intToBytes(int value) {
        return new byte[] { (byte) ((value >> 24) & 0xFF), (byte) ((value >> 16) & 0xFF),
                (byte) ((value >> 8) & 0xFF), (byte) (value & 0xFF) };
    }

    /**
     * 将大端字节数组转换为整数。
     *
     * @param bytes 大端字节数组
     * @return 整数值
     */
    public static int bytesToInt(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");
        if (bytes.length > 4) {
            throw new IllegalArgumentException("bytes length must be <= 4: " + bytes.length);
        }
        int value = 0;
        for (int i = 0; i < bytes.length; i++) {
            value = (value << 8) | (bytes[i] & 0xFF);
        }
        return value;
    }

    /**
     * 复制指定范围的字节到目标数组起始位置。
     *
     * @param src    源数组
     * @param from   起始位置
     * @param length 复制长度
     * @param dest   目标数组
     */
    public static void copy(byte[] src, int from, int length, byte[] dest) {
        System.arraycopy(src, from, dest, 0, length);
    }

    /**
     * 截取源数组前 length 个字节。
     *
     * @param src    源数组
     * @param length 截取长度
     * @return 新字节数组
     */
    public static byte[] subBytes(byte[] src, int length) {
        byte[] dest = new byte[length];
        copy(src, 0, length, dest);
        return dest;
    }
}
