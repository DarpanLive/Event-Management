package com.darpan.Event.Management.Service;

import com.darpan.Event.Management.Dto.ResponseDto.EventStatsResponseDto;
import com.darpan.Event.Management.Dto.TopDefectLineDto;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public interface StatsService {

    EventStatsResponseDto getMachineStats(
            String machineId,
            Instant start,
            Instant end
    );

    List<TopDefectLineDto> getTopDefectLines(
            String factoryId,
            Instant start,
            Instant end,
            int limit
    );
}
