package com.darpan.Event.Management.Service.Implementation;

import com.darpan.Event.Management.Dto.ResponseDto.EventStatsResponseDto;
import com.darpan.Event.Management.Dto.TopDefectLineDto;
import com.darpan.Event.Management.Repository.EventRepository;
import com.darpan.Event.Management.Service.StatsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final EventRepository eventRepository;

    private long safeLong(Object value) {
        return value == null ? 0L : ((Number) value).longValue();
    }

    private Object[] extract(List<Object[]> rows, int size) {
        if (rows == null || rows.isEmpty()) {
            return new Object[size];
        }
        return rows.get(0);
    }

    @Override
    public EventStatsResponseDto getMachineStats(String machineId, Instant start, Instant end) {

        List<Object[]> rows;

        // explicit handling for 4 window modes
        if (start == null && end == null) {
            rows = eventRepository.fetchStatsAll(machineId);
        } else if (start != null && end == null) {
            rows = eventRepository.fetchStatsFrom(machineId, start);
        } else if (start == null) {
            rows = eventRepository.fetchStatsTo(machineId, end);  // end exclusive inside repo
        } else {
            rows = eventRepository.fetchStatsBetween(machineId, start, end);  // [start, end)
        }

        Object[] row = extract(rows, 2);
        long events  = safeLong(row[0]);
        long defects = safeLong(row[1]);

        double hours = 1.0;

        if (start != null && end != null) {
            hours = (end.getEpochSecond() - start.getEpochSecond()) / 3600.0;
        } else if (start != null) {
            hours = (Instant.now().getEpochSecond() - start.getEpochSecond()) / 3600.0;
        } else if (end != null) {
            hours = 24.0;
        }

        hours = Math.max(1.0, hours);

        double rate = defects / hours;
        String status = rate < 2.0 ? "Healthy" : "Warning";

        return new EventStatsResponseDto(
                machineId, start, end, events, defects, rate, status
        );
    }

    @Override
    public List<TopDefectLineDto> getTopDefectLines(String factoryId, Instant start, Instant end, int limit) {

        List<Object[]> rows;

        if (start == null && end == null) {
            rows = eventRepository.fetchTopLinesAll(factoryId);
        } else if (start != null && end == null) {
            rows = eventRepository.fetchTopLinesFrom(factoryId, start);
        } else if (start == null) {
            rows = eventRepository.fetchTopLinesTo(factoryId, end);  // end exclusive
        } else {
            rows = eventRepository.fetchTopLinesBetween(factoryId, start, end); // [start, end)
        }

        List<TopDefectLineDto> result = new ArrayList<>();

        if (rows == null || rows.isEmpty()) {
            return result;
        }

        for (Object[] r : rows) {
            String lineId = (String) r[0];
            long defects = safeLong(r[1]);
            long events  = safeLong(r[2]);

            double percent = (events == 0) ? 0 : ((double) defects / events) * 100;

            result.add(new TopDefectLineDto(
                    lineId,
                    defects,
                    events,
                    Math.round(percent * 100.0) / 100.0
            ));
        }

        return result.size() > limit ? result.subList(0, limit) : result;
    }
}
