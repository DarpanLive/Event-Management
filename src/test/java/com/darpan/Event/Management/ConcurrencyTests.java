package com.darpan.Event.Management;

import com.darpan.Event.Management.Dto.RequestDto.EventRequestDto;
import com.darpan.Event.Management.Service.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.*;

@SpringBootTest
public class ConcurrencyTests {

    @Autowired
    private EventService eventService;

    private EventRequestDto event() {
        return new EventRequestDto(
                "E-CON",
                Instant.now(),
                "M-1",
                500,
                1,
                "F1",
                "L1"
        );
    }

    @Test
    void testConcurrentIngestionSafety() throws Exception {
        int threads = 20;
        ExecutorService exec = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            exec.submit(() -> {
                try {
                    eventService.processBatch(List.of(event()));
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        exec.shutdown();
    }
}
