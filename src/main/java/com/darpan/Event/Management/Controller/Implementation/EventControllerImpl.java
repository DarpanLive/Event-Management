package com.darpan.Event.Management.Controller.Implementation;

import com.darpan.Event.Management.Controller.EventController;
import com.darpan.Event.Management.Dto.RequestDto.EventRequestDto;
import com.darpan.Event.Management.Dto.ResponseDto.EventBatchResponseDto;
import com.darpan.Event.Management.Service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class EventControllerImpl implements EventController {

    private final EventService eventService;

    @Override
    public ResponseEntity<EventBatchResponseDto> ingestEvents(List<EventRequestDto> events) {
        return ResponseEntity.ok(eventService.processBatch(events));
    }
}
