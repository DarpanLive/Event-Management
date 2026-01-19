package com.darpan.Event.Management.Dto.RequestDto;


import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class EventRequestDto {

    private String eventId;
    private Instant eventTime;
    private String machineId;
    private Integer durationMs;
    private Integer defectCount;
    private String factoryId;
    private String lineId;
}
