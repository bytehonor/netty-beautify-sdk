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
 * 字符串 AES 工具。
 * <p>
 * 使用 NettyConstants 中的固定算法和密钥进行加解密，结果以十六进制字符串传递。
 * 历史协议使用 AES/ECB/NoPadding + 零填充，这里保持线缆兼容。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyAesUtils {

    private static final Logger LOG = LoggerFactory.getLogger(NettyAesUtils.class);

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
     * 加密字符串。
     *
     * @param text 明文
     * @return 十六进制密文，失败时返回 null
     */
    public static String encrypt(String text) {
        if (text == null) {
            return null;
        }
        try {
            byte[] plain = toBlockAlignedBytes(text.getBytes(StandardCharsets.UTF_8));
            Cipher cipher = ENCRYPT_CIPHER.get();
            cipher.init(Cipher.ENCRYPT_MODE, KEY_SPEC);
            byte[] encrypted = cipher.doFinal(plain);
            return NettyByteUtils.bytesToHex(encrypted);
        } catch (Exception e) {
            LOG.error("encrypt text failed, length:{}", text.length(), e);
            return null;
        }
    }

    /**
     * 解密十六进制密文。
     *
     * @param hexStr 十六进制密文
     * @return 明文，失败时返回 null
     */
    public static String decrypt(String hexStr) {
        if (hexStr == null) {
            return null;
        }
        if (hexStr.isEmpty()) {
            return "";
        }
        try {
            byte[] encrypted = NettyByteUtils.hexToBytes(hexStr);
            Cipher cipher = DECRYPT_CIPHER.get();
            cipher.init(Cipher.DECRYPT_MODE, KEY_SPEC);
            byte[] bytes = cipher.doFinal(encrypted);
            return new String(stripTrailingZeros(bytes), StandardCharsets.UTF_8);
        } catch (Exception e) {
            LOG.error("decrypt hexStr failed, hexLength:{}", hexStr.length(), e);
            return null;
        }
    }

    /**
     * 将任意长度字节补零到 16 字节整数倍；空数组保持为空。
     */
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
