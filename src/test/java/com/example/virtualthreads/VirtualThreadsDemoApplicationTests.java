package com.example.virtualthreads;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class VirtualThreadsDemoApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void virtualThreadsEnabled() {
        // Verify we can create virtual threads
        Thread vThread = Thread.ofVirtual().unstarted(() -> {});
        assert vThread.isVirtual() : "Virtual threads should be available in Java 25";
    }
}
