package com.gathin.tvhome;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ContinueWatchingTest {
    @Test
    public void plainHttpOnlyToHomeAddresses() {
        assertTrue(ContinueWatching.isLan("192.168.1.30"));
        assertTrue(ContinueWatching.isLan("10.0.0.5"));
        assertTrue(ContinueWatching.isLan("172.16.4.2"));
        assertTrue(ContinueWatching.isLan("127.0.0.1"));
        assertFalse(ContinueWatching.isLan("8.8.8.8"));
        assertFalse(ContinueWatching.isLan("172.32.0.1"));
        assertFalse(ContinueWatching.isLan(""));
        assertFalse(ContinueWatching.isLan(null));
    }
}
