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

    private static volatile String localIp;

    /**
     * 返回当前运行时可用处理器数量。
     *
     * @return 可用处理器数量
     */
    public static int fullThreads() {
        return Math.max(1, Runtime.getRuntime().availableProcessors());
    }

    /**
     * 返回一半可用处理器数量，处理器数量不超过 2 时保留原值。
     *
     * @return 建议线程数
     */
    public static int halfThreads() {
        int nThreads = fullThreads();
        if (nThreads > 2) {
            nThreads = nThreads / 2;
        }
        return Math.max(1, nThreads);
    }

    /**
     * 使用本机 IPv4 地址和端口生成实例标识。
     *
     * @param port 端口
     * @return 实例标识
     */
    public static String whoAmI(int port) {
        return whoAmI(localIp(), port);
    }

    /**
     * 使用名称和端口生成实例标识。
     *
     * @param name 名称或地址
     * @param port 端口
     * @return 实例标识
     */
    public static String whoAmI(String name, int port) {
        return new StringBuilder().append(name).append(":").append(port).toString();
    }

    /**
     * 兼容旧方法名。
     *
     * @param port 端口
     * @return 实例标识
     */
    @Deprecated
    public static String whoiam(int port) {
        return whoAmI(port);
    }

    /**
     * 兼容旧方法名。
     *
     * @param name 名称或地址
     * @param port 端口
     * @return 实例标识
     */
    @Deprecated
    public static String whoiam(String name, int port) {
        return whoAmI(name, port);
    }

    /**
     * 获取本机非回环、非虚拟网卡上的第一个可用 IPv4 地址。
     *
     * @return 本机 IPv4 地址，失败时返回 unknown
     */
    public static String localIp() {
        if (localIp != null && localIp.isEmpty() == false) {
            return localIp;
        }
        synchronized (NettyEnvUtils.class) {
            if (localIp != null && localIp.isEmpty() == false) {
                return localIp;
            }
            String found = null;
            try {
                Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
                while (interfaces != null && interfaces.hasMoreElements() && found == null) {
                    NetworkInterface ni = interfaces.nextElement();
                    if (ni.isLoopback() || ni.isVirtual() || ni.isUp() == false) {
                        continue;
                    }
                    Enumeration<InetAddress> addresses = ni.getInetAddresses();
                    while (addresses.hasMoreElements()) {
                        InetAddress ip = addresses.nextElement();
                        if (ip instanceof Inet4Address && ip.isLoopbackAddress() == false
                                && ip.isLinkLocalAddress() == false) {
                            found = ip.getHostAddress();
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                LOG.error("localIp error", e);
            }
            localIp = found == null ? "unknown" : found;
            return localIp;
        }
    }
}
