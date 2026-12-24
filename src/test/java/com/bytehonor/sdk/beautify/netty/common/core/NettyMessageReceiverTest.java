package com.bytehonor.sdk.beautify.netty.common.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.beautify.netty.common.model.NettyFrame;
import com.bytehonor.sdk.beautify.netty.common.model.NettyMessage;
import com.bytehonor.sdk.beautify.netty.common.model.NettyPayload;
import com.bytehonor.sdk.beautify.netty.common.util.NettyJsonUtils;
import com.bytehonor.sdk.beautify.netty.sample.SampleUser;

public class NettyMessageReceiverTest {

    @Test
    public void testDispatch() {
        NettyMessageReceiver receiver = new NettyMessageReceiver();
        AtomicInteger count = new AtomicInteger(0);
        receiver.addConsumer(new AbstractNettyConsumer<SampleUser>() {
            @Override
            public Class<SampleUser> target() {
                return SampleUser.class;
            }

            @Override
            public void process(String stamp, SampleUser target) {
                count.incrementAndGet();
            }
        });

        for (int i = 0; i < 10; i++) {
            receiver.onMessage(mock(i));
        }
        assertEquals(10, count.get());
    }

    @Test
    public void testUnknownSubject() {
        NettyMessageReceiver receiver = new NettyMessageReceiver();
        receiver.onMessage(mock(1));
    }

    private NettyMessage mock(int i) {
        NettyPayload payload = NettyPayload.of(SampleUser.of(i));
        return NettyMessage.of("stamp-test", NettyJsonUtils.toJson(NettyFrame.payload(payload)));
    }
}
