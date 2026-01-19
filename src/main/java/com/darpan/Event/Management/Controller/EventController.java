package com.darpan.Event.Management.Controller;

import com.darpan.Event.Management.Dto.RequestDto.EventRequestDto;
import com.darpan.Event.Management.Dto.ResponseDto.EventBatchResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
@CrossOrigin(origins = "*")
public interface EventController {

    @PostMapping("/batch")
    ResponseEntity<EventBatchResponseDto> ingestEvents(
            @RequestBody List<EventRequestDto> events);
}
