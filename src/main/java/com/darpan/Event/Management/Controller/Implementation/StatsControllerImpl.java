package com.darpan.Event.Management.Controller.Implementation;


import com.darpan.Event.Management.Controller.StatsController;
import com.darpan.Event.Management.Dto.ResponseDto.EventStatsResponseDto;
import com.darpan.Event.Management.Dto.TopDefectLineDto;
import com.darpan.Event.Management.Service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class StatsControllerImpl implements StatsController {

    private final StatsService statsService;

    @Override
    @GetMapping("/machine-stats")
    public ResponseEntity<EventStatsResponseDto> getMachineStats(
            @RequestParam String machineId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end) {

        return ResponseEntity.ok(
                statsService.getMachineStats(machineId, start, end)
        );
    }

    @Override
    @GetMapping("/top-defect-lines")
    public ResponseEntity<List<TopDefectLineDto>> getTopDefectLines(
            @RequestParam String factoryId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {

        return ResponseEntity.ok(
                statsService.getTopDefectLines(factoryId, start, end, limit)
        );
    }
}

