package com.darpan.Event.Management.Controller;

import com.darpan.Event.Management.Dto.ResponseDto.EventStatsResponseDto;
import com.darpan.Event.Management.Dto.TopDefectLineDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/events")
@CrossOrigin(origins = "*")
public interface StatsController {

    ResponseEntity<EventStatsResponseDto> getMachineStats(
            String machineId, Instant start, Instant end);

    ResponseEntity<List<TopDefectLineDto>> getTopDefectLines(
            String factoryId, Instant start, Instant end, Integer limit);
}
