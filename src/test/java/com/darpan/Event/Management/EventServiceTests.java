package com.darpan.Event.Management;

import com.darpan.Event.Management.Dto.RequestDto.EventRequestDto;
import com.darpan.Event.Management.Dto.ResponseDto.EventBatchResponseDto;
import com.darpan.Event.Management.Service.EventService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.transaction.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@SpringBootTest
@Transactional
public class EventServiceTests {

    @Autowired
    private EventService eventService;

    private EventRequestDto event(String id, Instant time, int duration) {
        return new EventRequestDto(
                id,
                time,
                "M-1",
                duration,
                1,
                "F1",
                "L1"
        );
    }

    // 1. same payload → dedupe
    @Test
    void testIdenticalDuplicateEventIdDedupe() {
        Instant ts = Instant.now();

        eventService.processBatch(List.of(event("E-1", ts, 1000)));
        EventBatchResponseDto r =
                eventService.processBatch(List.of(event("E-1", ts, 1000)));

        Assertions.assertEquals(1, r.getDeduped());
    }

    // 2. different payload → update
    @Test
    void testUpdateOnNewerReceivedTime() throws Exception {
        eventService.processBatch(List.of(
                event("E-2", Instant.now(), 1000)
        ));

        Thread.sleep(100);

        EventBatchResponseDto r = eventService.processBatch(List.of(
                event("E-2", Instant.now(), 2000)
        ));

        Assertions.assertEquals(1, r.getUpdated());
    }

    // 3. old payload again → UPDATE (as per your service)
    @Test
    void testOlderUpdateBecomesUpdateAgain() throws Exception {
        Instant oldTime = Instant.now();
        eventService.processBatch(List.of(event("E-3", oldTime, 1000)));

        Thread.sleep(100);

        eventService.processBatch(List.of(
                event("E-3", Instant.now(), 5000)
        ));

        EventBatchResponseDto r =
                eventService.processBatch(List.of(event("E-3", oldTime, 1000)));

        Assertions.assertEquals(1, r.getUpdated());
        Assertions.assertEquals(0, r.getDeduped());
    }

    // 4. invalid duration
    @Test
    void testInvalidDurationRejected() {
        EventBatchResponseDto r =
                eventService.processBatch(List.of(
                        event("E-4", Instant.now(), -1)
                ));

        Assertions.assertEquals(1, r.getRejected());
        Assertions.assertEquals(
                "INVALID_DURATION",
                r.getRejections().get(0).getReason()
        );
    }

    // 5. future eventTime
    @Test
    void testFutureEventTimeRejected() {
        EventBatchResponseDto r =
                eventService.processBatch(List.of(
                        event("E-5",
                                Instant.now().plus(20, ChronoUnit.MINUTES),
                                1000)
                ));

        Assertions.assertEquals(1, r.getRejected());
        Assertions.assertEquals(
                "FUTURE_EVENT_TIME",
                r.getRejections().get(0).getReason()
        );
    }
}
