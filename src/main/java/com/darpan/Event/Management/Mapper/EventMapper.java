package com.darpan.Event.Management.Mapper;

import com.darpan.Event.Management.Dto.RequestDto.EventRequestDto;
import com.darpan.Event.Management.Entity.EventEntity;
import com.darpan.Event.Management.Util.HashUtil;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class EventMapper {
    public EventEntity toEntity(EventRequestDto dto) {

        String rawPayload = dto.getEventId() + "|" +
                dto.getEventTime() + "|" +
                dto.getMachineId() + "|" +
                dto.getDurationMs() + "|" +
                dto.getDefectCount() + "|" +
                dto.getFactoryId() + "|" +
                dto.getLineId();

        String payloadHash = HashUtil.sha256(rawPayload);


        EventEntity entity = new EventEntity();
        entity.setEventId(dto.getEventId());
        entity.setEventTime(dto.getEventTime());
        entity.setReceivedTime(Instant.now());
        entity.setMachineId(dto.getMachineId());
        entity.setDurationMs(dto.getDurationMs());
        entity.setDefectCount(dto.getDefectCount());
        entity.setFactoryId(dto.getFactoryId());
        entity.setLineId(dto.getLineId());
        entity.setPayloadHash(payloadHash);

        return entity;
    }
}
