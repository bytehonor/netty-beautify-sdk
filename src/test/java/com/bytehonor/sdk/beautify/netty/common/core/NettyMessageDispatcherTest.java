package com.bytehonor.sdk.beautify.netty.common.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.beautify.netty.common.model.NettyMessage;
import com.bytehonor.sdk.beautify.netty.common.model.NettyPayload;
import com.bytehonor.sdk.beautify.netty.common.util.NettyJsonUtils;
import com.bytehonor.sdk.beautify.netty.sample.SampleUser;

public class NettyMessageDispatcherTest {

    @Test
    public void testDispatch() {
        NettyMessageDispatcher dispatcher = new NettyMessageDispatcher();
        AtomicInteger count = new AtomicInteger(0);
        dispatcher.addConsumer(new AbstractNettyConsumer<SampleUser>() {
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
            dispatcher.onMessage("stamp-test", mock(i));
        }
        assertEquals(10, count.get());
    }

    @Test
    public void testUnknownSubject() {
        NettyMessageDispatcher dispatcher = new NettyMessageDispatcher();
        dispatcher.onMessage("stamp-test", mock(1));
    }

    @Test
    public void testNullText() {
        NettyMessageDispatcher dispatcher = new NettyMessageDispatcher();
        dispatcher.onMessage("stamp-test", null);
    }

    private String mock(int i) {
        NettyPayload payload = NettyPayload.of(SampleUser.of(i));
        return NettyJsonUtils.toJson(NettyMessage.payload(payload));
    }
}
