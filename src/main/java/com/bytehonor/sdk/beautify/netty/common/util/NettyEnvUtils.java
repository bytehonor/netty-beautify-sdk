package com.bytehonor.sdk.beautify.netty.common.util;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 运行环境工具。
 * <p>
 * 提供线程数建议、本机地址识别和 host:port 标识生成。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyEnvUtils {

    private static final Logger LOG = LoggerFactory.getLogger(NettyEnvUtils.class);

    private static String LOCAL_IP = "";

    /**
     * 返回当前运行时可用处理器数量。
     *
     * @return 可用处理器数量
     */
    public static int fullThreads() {
        int nThreads = Runtime.getRuntime().availableProcessors();
        return nThreads;
    }

    /**
     * 返回一半可用处理器数量，处理器数量不超过 2 时保留原值。
     *
     * @return 建议线程数
     */
    public static int halfThreads() {
        int nThreads = Runtime.getRuntime().availableProcessors();
        if (nThreads > 2) {
            nThreads = nThreads / 2;
        }
        return nThreads;
    }

    /**
     * 使用本机 IPv4 地址和端口生成实例标识。
     *
     * @param port 端口
     * @return 实例标识
     */
    public static String whoiam(int port) {
        return whoiam(localIp(), port);
    }

    /**
     * 使用名称和端口生成实例标识。
     *
     * @param name 名称或地址
     * @param port 端口
     * @return 实例标识
     */
    public static String whoiam(String name, int port) {
        return new StringBuilder().append(name).append(":").append(port).toString();
    }

    /**
     * 获取本机非回环、非虚拟网卡上的 IPv4 地址。
     *
     * @return 本机 IPv4 地址，失败时返回 unknown
     */
    public static String localIp() {
        if (LOCAL_IP != null && LOCAL_IP.isEmpty() == false) {
            return LOCAL_IP;
        }
        try {
            Enumeration<NetworkInterface> list = NetworkInterface.getNetworkInterfaces();
            InetAddress ip = null;
            while (list.hasMoreElements()) {
                NetworkInterface ni = (NetworkInterface) list.nextElement();
                if (ni.isLoopback() || ni.isVirtual() || !ni.isUp()) {
                    continue;
                } else {
                    Enumeration<InetAddress> addresses = ni.getInetAddresses();
                    while (addresses.hasMoreElements()) {
                        ip = addresses.nextElement();
                        if (ip != null && ip instanceof Inet4Address) {
                            LOCAL_IP = ip.getHostAddress();
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOG.error("error", e);
            LOCAL_IP = "unknown";
        }
        return LOCAL_IP;
    }
}
