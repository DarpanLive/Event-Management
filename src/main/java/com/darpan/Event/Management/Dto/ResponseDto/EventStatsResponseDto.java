package com.darpan.Event.Management.Dto.ResponseDto;


import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class EventStatsResponseDto {

    private String machineId;
    private Instant start;
    private Instant end;

    private long eventsCount;
    private long defectsCount;

    private double avgDefectRate;

    private String status;
}
