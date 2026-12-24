package com.bytehonor.sdk.beautify.netty.common.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.beautify.netty.common.exception.NettyBeautifyException;
import com.bytehonor.sdk.beautify.netty.common.util.NettyJsonUtils;

public class NettyPayloadTest {

    @Test
    public void testObjectRoundTrip() {
        SubscribeRequest request = SubscribeRequest.yes("test");
        NettyPayload payload = NettyPayload.of(request);
        NettyPayload parsed = NettyJsonUtils.fromJson(payload.toString(), NettyPayload.class);
        SubscribeRequest result = parsed.reflect(SubscribeRequest.class);
        assertEquals(request.getSubject(), result.getSubject());
        assertEquals(request.getSubscribed(), result.getSubscribed());
    }

    @Test
    public void testStringRoundTrip() {
        String text = "hello world";
        NettyPayload payload = NettyPayload.of(text);
        assertEquals(text, payload.reflect(String.class));
    }

    @Test
    public void testSubjectMismatch() {
        NettyPayload payload = NettyPayload.of("abc");
        assertThrows(NettyBeautifyException.class, () -> payload.reflect(Integer.class));
    }
}
