package com.bytehonor.sdk.beautify.netty.common.limiter;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.beautify.netty.common.cache.ChannelCacheHolder;
import com.bytehonor.sdk.beautify.netty.common.cache.SubjectChannelCacheHolder;
import com.bytehonor.sdk.beautify.netty.common.cache.TestChannel;

import io.netty.channel.embedded.EmbeddedChannel;

public class SubjectLimiterRegistryTest {

    @Test
    public void testLimitClosesOverflowChannel() {
        String subject = "limiter-subject";
        EmbeddedChannel channel1 = new EmbeddedChannel(new TestChannel());
        EmbeddedChannel channel2 = new EmbeddedChannel(new TestChannel());
        ChannelCacheHolder.add(channel1);
        ChannelCacheHolder.add(channel2);
        SubjectChannelCacheHolder.put(subject, channel1.id());
        SubjectChannelCacheHolder.put(subject, channel2.id());

        SubjectLimiterRegistry.limit(subject, 1);
        int openCount = (channel1.isOpen() ? 1 : 0) + (channel2.isOpen() ? 1 : 0);
        assertTrue(openCount == 1);
        assertTrue(SubjectChannelCacheHolder.list(subject).size() == 1);

        SubjectLimiterRegistry.limit(subject, 0);
        assertFalse(channel1.isOpen() || channel2.isOpen());
        assertTrue(SubjectChannelCacheHolder.list(subject).isEmpty());
    }
}
