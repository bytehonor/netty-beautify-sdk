package com.bytehonor.sdk.beautify.netty.common.util;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.beautify.netty.common.constant.NettyConstants;
import com.bytehonor.sdk.beautify.netty.common.exception.NettyBeautifyException;

import io.netty.buffer.ByteBuf;

/**
 * SDK 自定义字节协议编解码工具。
 * <p>
 * 负责构建、校验和解析 head + length + data + check + end 格式的协议帧。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyFrameCodec {

    private static final Logger LOG = LoggerFactory.getLogger(NettyFrameCodec.class);

    private static final int MIN_FRAME_SIZE = NettyConstants.HEAD_SIZE + NettyConstants.LENGTH_FIELD_LENGTH
            + NettyConstants.CHECK_SIZE + NettyConstants.END_SIZE;

    /**
     * 将字符串内容构建为可发送的协议字节（UTF-8）。
     *
     * @param data 业务文本
     * @return 完整协议帧字节
     */
    public static byte[] build(String data) {
        Objects.requireNonNull(data, "data");
        return buildBytes(data.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 构建完整协议帧。
     *
     * @param data data 区域字节
     * @return 完整协议帧字节
     */
    public static byte[] buildBytes(byte[] data) {
        Objects.requireNonNull(data, "data");

        int dataLength = data.length;
        int total = totalSizeFromData(dataLength);
        byte[] frame = new byte[total];
        frame[0] = NettyConstants.HEAD;

        int lengthValue = dataLength + NettyConstants.CHECK_SIZE + NettyConstants.END_SIZE;
        byte[] lengthBytes = NettyByteUtils.intToBytes(lengthValue);
        System.arraycopy(lengthBytes, 0, frame, NettyConstants.HEAD_SIZE, NettyConstants.LENGTH_FIELD_LENGTH);
        System.arraycopy(data, 0, frame, NettyConstants.HEAD_SIZE + NettyConstants.LENGTH_FIELD_LENGTH, dataLength);

        int checkValue = NettyByteUtils.sumBytes(buildCheckBytes(frame));
        byte[] checkBytes = NettyByteUtils.intToBytes(checkValue);
        int checkOffset = total - NettyConstants.CHECK_SIZE - NettyConstants.END_SIZE;
        System.arraycopy(checkBytes, 0, frame, checkOffset, NettyConstants.CHECK_SIZE);
        frame[total - 1] = NettyConstants.END;
        return frame;
    }

    /**
     * 截取参与校验和计算的字节：length + data。
     *
     * @param frame 完整协议帧
     * @return 参与校验的字节
     */
    public static byte[] buildCheckBytes(byte[] frame) {
        Objects.requireNonNull(frame, "frame");

        int checkLength = frame.length - NettyConstants.HEAD_SIZE - NettyConstants.CHECK_SIZE
                - NettyConstants.END_SIZE;
        if (checkLength < NettyConstants.LENGTH_FIELD_LENGTH) {
            throw new NettyBeautifyException("frame too short for check: " + frame.length);
        }
        byte[] checks = new byte[checkLength];
        System.arraycopy(frame, NettyConstants.HEAD_SIZE, checks, 0, checkLength);
        return checks;
    }

    public static int totalSizeFromData(int dataLength) {
        // head(1) + length(4) + data(N) + check(4) + end(1)
        return NettyConstants.HEAD_SIZE + NettyConstants.LENGTH_FIELD_LENGTH + dataLength + NettyConstants.CHECK_SIZE
                + NettyConstants.END_SIZE;
    }

    public static int dataSizeFromTotal(int total) {
        return total - NettyConstants.HEAD_SIZE - NettyConstants.LENGTH_FIELD_LENGTH - NettyConstants.CHECK_SIZE
                - NettyConstants.END_SIZE;
    }

    /**
     * 读取 ByteBuf 并释放引用计数。
     *
     * @param buf ByteBuf
     * @return 拷贝出的字节数组
     */
    public static byte[] readBytes(ByteBuf buf) {
        Objects.requireNonNull(buf, "buf");
        try {
            byte[] bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);
            return bytes;
        } finally {
            buf.release();
        }
    }

    /**
     * 校验协议帧的头、尾、长度和校验和。
     *
     * @param bytes 完整协议帧字节
     */
    public static void validate(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");

        int total = bytes.length;
        if (total < MIN_FRAME_SIZE) {
            LOG.error("bytes total length invalid:{}", total);
            throw new NettyBeautifyException("frame total length invalid: " + total);
        }
        if (NettyConstants.HEAD != bytes[0]) {
            LOG.error("bytes HEAD invalid:{}", bytes[0]);
            throw new NettyBeautifyException("frame HEAD invalid: " + bytes[0]);
        }
        if (NettyConstants.END != bytes[total - 1]) {
            LOG.error("bytes END invalid:{}", bytes[total - 1]);
            throw new NettyBeautifyException("frame END invalid: " + bytes[total - 1]);
        }

        int lengthValue = parseLengthValue(bytes);
        int expectedTotal = NettyConstants.HEAD_SIZE + NettyConstants.LENGTH_FIELD_LENGTH + lengthValue;
        if (total != expectedTotal) {
            LOG.error("total:{} != expectedTotal:{}", total, expectedTotal);
            throw new NettyBeautifyException("frame length mismatch, actual:" + total + ", expected:" + expectedTotal);
        }
        int dataSize = dataSizeFromTotal(total);
        if (dataSize < 0 || lengthValue != dataSize + NettyConstants.CHECK_SIZE + NettyConstants.END_SIZE) {
            throw new NettyBeautifyException("frame length invalid: " + lengthValue);
        }

        int checkValue1 = NettyByteUtils.bytesToInt(parseCheckBytes(bytes));
        int checkValue2 = NettyByteUtils.sumBytes(buildCheckBytes(bytes));
        if (checkValue1 != checkValue2) {
            LOG.error("checkValue1:{} != checkValue2:{}", checkValue1, checkValue2);
            throw new NettyBeautifyException("frame check failed: " + checkValue1 + " != " + checkValue2);
        }
    }

    /**
     * 解析 length 字段原始字节。
     *
     * @param bytes 完整协议帧字节
     * @return length 字段字节
     */
    public static byte[] parseLengthBytes(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");
        byte[] copy = new byte[NettyConstants.LENGTH_FIELD_LENGTH];
        NettyByteUtils.copy(bytes, NettyConstants.LENGTH_FIELD_OFFSET, NettyConstants.LENGTH_FIELD_LENGTH, copy);
        return copy;
    }

    /**
     * 解析 length 字段整数值。
     *
     * @param bytes 完整协议帧字节
     * @return length 字段值
     */
    public static int parseLengthValue(byte[] bytes) {
        return NettyByteUtils.bytesToInt(parseLengthBytes(bytes));
    }

    /**
     * 解析 check 字段原始字节。
     *
     * @param bytes 完整协议帧字节
     * @return check 字段字节
     */
    public static byte[] parseCheckBytes(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");
        int total = bytes.length;
        byte[] copy = new byte[NettyConstants.CHECK_SIZE];
        if (total < MIN_FRAME_SIZE) {
            throw new NettyBeautifyException("frame too short for check: " + total);
        }
        int from = total - NettyConstants.CHECK_SIZE - NettyConstants.END_SIZE;
        NettyByteUtils.copy(bytes, from, NettyConstants.CHECK_SIZE, copy);
        return copy;
    }

    /**
     * 解析 data 区域原始字节。
     *
     * @param bytes 完整协议帧字节
     * @return data 区域字节
     */
    public static byte[] parseDataBytes(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes");
        int lengthData = dataSizeFromTotal(bytes.length);
        if (lengthData < 0) {
            throw new NettyBeautifyException("frame too short for data: " + bytes.length);
        }
        byte[] copy = new byte[lengthData];
        int from = NettyConstants.HEAD_SIZE + NettyConstants.LENGTH_FIELD_LENGTH;
        NettyByteUtils.copy(bytes, from, lengthData, copy);
        return copy;
    }

    /**
     * 解析 data 区域为 UTF-8 字符串。
     *
     * @param bytes 完整协议帧字节
     * @return data 文本
     */
    public static String parseData(byte[] bytes) {
        return new String(parseDataBytes(bytes), StandardCharsets.UTF_8);
    }
}
