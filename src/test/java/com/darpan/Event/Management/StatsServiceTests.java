package com.darpan.Event.Management;

import com.darpan.Event.Management.Dto.RequestDto.EventRequestDto;
import com.darpan.Event.Management.Dto.ResponseDto.EventStatsResponseDto;
import com.darpan.Event.Management.Service.EventService;
import com.darpan.Event.Management.Service.StatsService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.transaction.Transactional;
import java.time.Instant;
import java.util.List;

@SpringBootTest
@Transactional
public class StatsServiceTests {

    @Autowired
    private EventService eventService;

    @Autowired
    private StatsService statsService;

    private EventRequestDto event(String id, Instant time, int defects) {
        return new EventRequestDto(
                id,
                time,
                "M-1",
                500,
                defects,
                "F1",
                "L1"
        );
    }

    // defectCount = -1 ignored
    @Test
    void testDefectMinusOneIgnoredInStats() {
        Instant now = Instant.now();

        eventService.processBatch(List.of(
                event("S-1", now, 5),
                event("S-2", now.plusSeconds(1), -1)
        ));

        EventStatsResponseDto stats =
                statsService.getMachineStats(
                        "M-1",
                        now.minusSeconds(1),
                        now.plusSeconds(10)
                );

        Assertions.assertEquals(5, stats.getDefectsCount());
    }

    // start inclusive, end exclusive
    @Test
    void testStartEndBoundaryCorrectness() {
        Instant start = Instant.now();
        Instant end = start.plusSeconds(60);

        eventService.processBatch(List.of(event("S-3", start, 1)));
        eventService.processBatch(List.of(event("S-4", end, 1)));

        EventStatsResponseDto stats =
                statsService.getMachineStats("M-1", start, end);

        Assertions.assertEquals(1, stats.getEventsCount());
    }
}
