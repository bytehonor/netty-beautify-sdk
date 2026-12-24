package com.bytehonor.sdk.beautify.netty.common.util;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.beautify.netty.common.constant.NettyConstants;
import com.bytehonor.sdk.beautify.netty.common.exception.NettyBeautifyException;

/**
 * 字节数组 AES 工具。
 * <p>
 * 使用 NettyConstants 中的固定算法和密钥处理二进制数据，采用零填充兼容历史协议。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyAesByteUtils {

    private static final Logger LOG = LoggerFactory.getLogger(NettyAesByteUtils.class);

    private static final int BLOCK_SIZE = 16;

    private static final byte[] KEY_BYTES = toBlockAlignedBytes(NettyConstants.AES_KEY.getBytes(StandardCharsets.UTF_8));

    private static final SecretKeySpec KEY_SPEC = new SecretKeySpec(KEY_BYTES, "AES");

    private static final ThreadLocal<Cipher> ENCRYPT_CIPHER = ThreadLocal.withInitial(() -> newCipher(Cipher.ENCRYPT_MODE));

    private static final ThreadLocal<Cipher> DECRYPT_CIPHER = ThreadLocal.withInitial(() -> newCipher(Cipher.DECRYPT_MODE));

    private static Cipher newCipher(int mode) {
        try {
            Cipher cipher = Cipher.getInstance(NettyConstants.AES_MODE);
            cipher.init(mode, KEY_SPEC);
            return cipher;
        } catch (Exception e) {
            throw new NettyBeautifyException("init AES cipher failed", e);
        }
    }

    /**
     * 加密字节数组。
     *
     * @param data 明文字节
     * @return 密文字节，失败时返回 null
     */
    public static byte[] encrypt(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            byte[] plain = toBlockAlignedBytes(data);
            Cipher cipher = ENCRYPT_CIPHER.get();
            cipher.init(Cipher.ENCRYPT_MODE, KEY_SPEC);
            return cipher.doFinal(plain);
        } catch (Exception e) {
            LOG.error("encrypt data failed, length:{}", data.length, e);
            return null;
        }
    }

    /**
     * 解密字节数组，并去除协议零填充。
     *
     * @param data 密文字节
     * @return 明文字节，失败时返回 null
     */
    public static byte[] decrypt(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            Cipher cipher = DECRYPT_CIPHER.get();
            cipher.init(Cipher.DECRYPT_MODE, KEY_SPEC);
            byte[] decrypted = cipher.doFinal(data);
            return stripTrailingZeros(decrypted);
        } catch (Exception e) {
            LOG.error("decrypt data failed, length:{}", data.length, e);
            return null;
        }
    }

    private static byte[] toBlockAlignedBytes(byte[] data) {
        if (data.length == 0) {
            return new byte[0];
        }
        int len = ((data.length + BLOCK_SIZE - 1) / BLOCK_SIZE) * BLOCK_SIZE;
        return Arrays.copyOf(data, len);
    }

    private static byte[] stripTrailingZeros(byte[] data) {
        int len = data.length;
        while (len > 0 && data[len - 1] == 0) {
            len--;
        }
        return Arrays.copyOf(data, len);
    }
}
