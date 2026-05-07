package com.bytehonor.sdk.beautify.netty.common.util;

import java.util.Objects;

/**
 * Class 查找工具。
 *
 * @author lijianqiang
 *
 */
public class ClasszUtils {

    /**
     * 根据类全限定名查找 Class。
     *
     * @param className 类全限定名
     * @return Class 对象
     * @throws ClassNotFoundException 类不存在
     */
    public static Class<?> find(String className) throws ClassNotFoundException {
        Objects.requireNonNull(className, "className");
        return Class.forName(className);
    }
}
