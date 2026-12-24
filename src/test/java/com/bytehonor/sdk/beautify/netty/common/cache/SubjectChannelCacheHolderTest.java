package com.bytehonor.sdk.beautify.netty.common.cache;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class SubjectChannelCacheHolderTest {

    private static final String SUBJECT = "test";

    @Test
    public void testConcurrentPutRemove() throws Exception {
        SubjectChannelCacheHolder.put(SUBJECT, new TestChannel());

        Thread thread1 = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                TestChannel channelId = new TestChannel();
                SubjectChannelCacheHolder.put(SUBJECT, channelId);
                if (i % 2 == 0) {
                    SubjectChannelCacheHolder.remove(SUBJECT, channelId);
                }
            }
        });
        thread1.setName("test-1");

        Thread thread2 = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                TestChannel channelId = new TestChannel();
                SubjectChannelCacheHolder.put(SUBJECT, channelId);
                if (i % 2 == 1) {
                    SubjectChannelCacheHolder.remove(SUBJECT, channelId);
                }
            }
        });
        thread2.setName("test-2");

        thread1.start();
        thread2.start();
        thread1.join();
        thread2.join();

        assertEquals(101, SubjectChannelCacheHolder.list(SUBJECT).size());
    }

    @Test
    public void testRemoveCleansEmptySubject() {
        String subject = "cleanup-subject";
        TestChannel channel = new TestChannel();
        SubjectChannelCacheHolder.put(subject, channel);
        assertTrue(SubjectChannelCacheHolder.exists(subject, channel));
        SubjectChannelCacheHolder.remove(subject, channel);
        assertTrue(SubjectChannelCacheHolder.list(subject).isEmpty());
        assertTrue(SubjectChannelCacheHolder.entrySet().stream()
                .noneMatch(entry -> subject.equals(entry.getKey())));
    }
}
