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

    private static final String CHARS = "0123456789abcdef";

    /**
     * 将字节数组转换为连续小写十六进制字符串。
     *
     * @param bytes 字节数组
     * @return 十六进制字符串
     */
    public static String bytesToHexStrings(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");

        StringBuilder stringBuilder = new StringBuilder("");
        if (bytes == null || bytes.length <= 0) {
            return null;
        }
        for (int i = 0; i < bytes.length; i++) {
            stringBuilder.append(byteToHexString(bytes[i]));
        }
        return stringBuilder.toString();
    }

    /**
     * 将单个字节转换为两位小写十六进制字符串。
     *
     * @param by 字节
     * @return 两位十六进制字符串
     */
    public static String byteToHexString(byte by) {
        StringBuilder stringBuilder = new StringBuilder("");
        int v = by & 0xFF;
        String hv = Integer.toHexString(v);
        if (hv.length() < 2) {
            stringBuilder.append(0);
        }
        stringBuilder.append(hv);
        return stringBuilder.toString();
    }

    /**
     * 将十六进制字符串转换为字节数组。
     * 
     * @param hexString 十六进制字符串
     * @return 字节数组
     */
    public static byte[] hexStringToBytes(String hexString) {
        if (hexString == null || hexString.equals("")) {
            return null;
        }
        hexString = hexString.toLowerCase();
        int length = hexString.length() / 2;
        char[] hexChars = hexString.toCharArray();
        byte[] d = new byte[length];
        for (int i = 0; i < length; i++) {
            int pos = i * 2;
            d[i] = (byte) (charToByte(hexChars[pos]) << 4 | charToByte(hexChars[pos + 1]));
        }
        return d;
    }

    /**
     * 将十六进制字符转换为 0-15 的字节值。
     * 
     * @param c 十六进制字符
     * @return 字节值
     */
    private static byte charToByte(char c) {
        return (byte) CHARS.indexOf(c);
    }

    /**
     * 按无符号字节值计算累加和。
     *
     * @param bytes 字节数组
     * @return 累加和
     */
    public static int sumBytes(byte[] bytes) {
        int check = 0x00;
        for (int i = 0; i < bytes.length; i++) {
            check += byteToInt(bytes[i]);
        }
        return check;
    }
    
    private static int byteToInt(byte b) {
        return (int) (b & 0xff);
    }

    public static byte[] intToByte2(int i) {
        byte[] result = new byte[2];
        result[0] = (byte) ((i >> 8) & 0xFF);
        result[1] = (byte) (i & 0xFF);
        return result;
    }

    /**
     * 将整数转换为 4 字节大端数组。
     *
     * @param i 整数
     * @return 4 字节大端数组
     */
    public static byte[] intToByte4(int i) {
        byte[] result = new byte[4];
        result[0] = (byte) ((i >> 24) & 0xFF);
        result[1] = (byte) ((i >> 16) & 0xFF);
        result[2] = (byte) ((i >> 8) & 0xFF);
        result[3] = (byte) (i & 0xFF);
        return result;
    }

    /**
     * 将大端字节数组转换为整数。
     *
     * @param bytes 大端字节数组
     * @return 整数值
     */
    public static int bytesToInt(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");
        int value = 0;
        int total = bytes.length;
        for (int i = 0; i < total; i++) {
            int shift = (total - 1 - i) * 8;
            value += (bytes[i] & 0xFF) << shift;
        }
        return value;
    }

    public static int byte2ToInt(byte[] bytes) {
        int value = 0;
        for (int i = 0; i < 2; i++) {
            int shift = (1 - i) * 8;
            value += (bytes[i] & 0xFF) << shift;
        }
        return value;
    }

    public static int byte4ToInt(byte[] bytes) {
        int value = 0;
        for (int i = 0; i < 4; i++) {
            int shift = (3 - i) * 8;
            value += (bytes[i] & 0xFF) << shift;
        }
        return value;
    }

    public static void copy(byte[] src, int length, byte[] dest) {
        copy(src, length, dest);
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
