package com.bytehonor.sdk.beautify.netty.common.util;

import java.io.IOException;
import java.io.InputStream;
import java.security.KeyStore;
import java.util.Objects;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.TrustManagerFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;

import com.bytehonor.sdk.beautify.netty.common.constant.NettyConstants;
import com.bytehonor.sdk.beautify.netty.common.exception.NettyBeautifyException;

import io.netty.handler.ssl.ClientAuth;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;

/**
 * <pre>
 * TLS 配置工具。
 * 
 * https://blog.csdn.net/luo15242208310/article/details/108215019
 * 
 * https://blog.csdn.net/luo15242208310/article/details/108195803
 * </pre>
 * 
 * @author lijianqiang
 *
 */
public class NettySslUtils {

    private static final Logger LOG = LoggerFactory.getLogger(NettySslUtils.class);

    /**
     * 创建服务端 SslContext。
     *
     * @param password JKS 证书密码
     * @return 服务端 SslContext
     */
    public static SslContext server(String password) {
        Objects.requireNonNull(password, "password");

        try {
            InputStream is = readJksStream();

            KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            keyStore.load(is, password.toCharArray());

            KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance("SunX509");
            keyManagerFactory.init(keyStore, password.toCharArray());

            SslContext sslContext = SslContextBuilder.forServer(keyManagerFactory).clientAuth(ClientAuth.NONE).build();
            return sslContext;
        } catch (Exception e) {
            LOG.error("error", e);
            throw new NettyBeautifyException(e);
        }
    }

    /**
     * 从 classpath 读取默认 JKS 证书。
     *
     * @return JKS 输入流
     * @throws IOException 证书读取失败
     */
    private static InputStream readJksStream() throws IOException {
        ClassPathResource resource = new ClassPathResource(NettyConstants.JKS_FILE_PATH);
        InputStream is = resource.getInputStream(); // InputStream is = new FileInputStream(jksPath);
        if (is == null) {
            throw new NettyBeautifyException(NettyConstants.JKS_FILE_PATH + " no jks file!");
        }
        return is;
    }

    /**
     * 创建客户端 SslContext。
     *
     * @param password JKS 证书密码
     * @return 客户端 SslContext
     */
    public static SslContext client(String password) {
        Objects.requireNonNull(password, "password");
        try {
            InputStream is = readJksStream();

            KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            keyStore.load(is, password.toCharArray());

            TrustManagerFactory factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            factory.init(keyStore);

            SslContext sslContext = SslContextBuilder.forClient().trustManager(factory).build();
            return sslContext;
        } catch (Exception e) {
            LOG.error("error", e);
            throw new NettyBeautifyException(e);
        }
    }

    /**
     * 创建服务端模式 SSLEngine。
     *
     * @param password JKS 证书密码
     * @return 服务端模式 SSLEngine
     */
    public static SSLEngine serverSsl(String password) {
        Objects.requireNonNull(password, "password");

        try {
            InputStream is = readJksStream();

            KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            keyStore.load(is, password.toCharArray());

            KeyManagerFactory factory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            factory.init(keyStore, password.toCharArray());

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(factory.getKeyManagers(), null, null);

            // 生成sslEngine
            SSLEngine sslEngine = sslContext.createSSLEngine();
            // 是否客户端模式 - 服务端模式 false, 客户端模式true
            sslEngine.setUseClientMode(false);
            // 是否需要验证客户端（双向验证） - 单向验证 fasle
            sslEngine.setNeedClientAuth(false);
            return sslEngine;
        } catch (Exception e) {
            LOG.error("error", e);
            throw new NettyBeautifyException(e);
        }
    }

    /**
     * 创建客户端模式 SSLEngine。
     *
     * @param password JKS 证书密码
     * @return 客户端模式 SSLEngine
     */
    public static SSLEngine clientSsl(String password) {
        Objects.requireNonNull(password, "password");

        try {
            InputStream is = readJksStream();

            KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            keyStore.load(is, password.toCharArray());

            TrustManagerFactory factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            factory.init(keyStore);

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, factory.getTrustManagers(), null);

            // 生成sslEngine
            SSLEngine sslEngine = sslContext.createSSLEngine();
            // 是否客户端模式 - 服务端模式 false, 客户端模式true
            sslEngine.setUseClientMode(true);
            // 是否需要验证客户端（双向验证） - 单向验证 fasle
            sslEngine.setNeedClientAuth(false);
            return sslEngine;
        } catch (Exception e) {
            LOG.error("error", e);
            throw new NettyBeautifyException(e);
        }
    }
}
