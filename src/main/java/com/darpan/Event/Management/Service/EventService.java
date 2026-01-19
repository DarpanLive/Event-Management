package com.darpan.Event.Management.Service;

import com.darpan.Event.Management.Dto.RequestDto.EventRequestDto;
import com.darpan.Event.Management.Dto.ResponseDto.EventBatchResponseDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface EventService {

    EventBatchResponseDto processBatch(List<EventRequestDto> events);
}
