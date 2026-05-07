package com.bytehonor.sdk.beautify.netty.common.core;

import com.bytehonor.sdk.beautify.netty.common.constant.NettyConstants;

import io.netty.handler.codec.LengthFieldBasedFrameDecoder;

/**
 * 基于自定义 length 字段的 Netty 拆包器。
 * <p>
 * 默认读取 head 后 4 字节 length 字段，避免 TCP 粘包和半包影响上层解析。
 * </p>
 *
 * @author lijianqiang
 *
 */
public class NettyLengthFrameDecoder extends LengthFieldBasedFrameDecoder {

    public NettyLengthFrameDecoder() {
        this(NettyConstants.MAX_FRAME_LENGTH, NettyConstants.LENGTH_FIELD_OFFSET, NettyConstants.LENGTH_FIELD_LENGTH, 0,
                0);
    }

    public NettyLengthFrameDecoder(int maxFrameLength, int lengthFieldOffset, int lengthFieldLength,
            int lengthAdjustment, int initialBytesToStrip) {
        super(maxFrameLength, lengthFieldOffset, lengthFieldLength, lengthAdjustment, initialBytesToStrip);
    }

}
