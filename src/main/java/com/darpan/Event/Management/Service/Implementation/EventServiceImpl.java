package com.darpan.Event.Management.Service.Implementation;

import com.darpan.Event.Management.Dto.RequestDto.EventRequestDto;
import com.darpan.Event.Management.Dto.ResponseDto.EventBatchResponseDto;
import com.darpan.Event.Management.Entity.EventEntity;
import com.darpan.Event.Management.Mapper.EventMapper;
import com.darpan.Event.Management.Repository.EventRepository;
import com.darpan.Event.Management.Service.EventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;

    private static final long SIX_HOURS_MS = 6 * 60 * 60 * 1000;
    private static final long FIFTEEN_MINUTES_MS = 15 * 60 * 1000;

    @Override
    @Transactional
    public EventBatchResponseDto processBatch(List<EventRequestDto> events) {

        EventBatchResponseDto response = new EventBatchResponseDto();

        for (EventRequestDto dto : events) {

            // 1️⃣ VALIDATION
            String validationError = validate(dto);
            if (validationError != null) {
                response.getRejections().add(
                        new EventBatchResponseDto.RejectionInfo(dto.getEventId(), validationError)
                );
                response.setRejected(response.getRejected() + 1);
                continue;
            }

            // 2️⃣ DTO → Entity (Mapper sets receivedTime = Instant.now())
            EventEntity incoming = eventMapper.toEntity(dto);

            // Safety: always enforce receivedTime set by backend
            incoming.setReceivedTime(Instant.now());

            // 3️⃣ FIND EXISTING EVENT
            Optional<EventEntity> existingOpt = eventRepository.findByEventId(dto.getEventId());

            if (!existingOpt.isPresent()) {

                // NEW EVENT — handle thread-safety
                try {
                    eventRepository.save(incoming);
                    response.setAccepted(response.getAccepted() + 1);
                } catch (DataIntegrityViolationException e) {
                    log.warn("Race condition on eventId {} → duplicate detected", dto.getEventId());
                    response.setDeduped(response.getDeduped() + 1);
                }

                continue;
            }

            // 4️⃣ EXISTING EVENT FOUND
            EventEntity existing = existingOpt.get();

            // DEDUPE — SAME PAYLOAD HASH
            if (existing.getPayloadHash().equals(incoming.getPayloadHash())) {
                response.setDeduped(response.getDeduped() + 1);
                continue;
            }

            // UPDATE LOGIC:
            // ✔ DO NOT compare incoming DTO receivedTime
            // ✔ Compare backend-set receivedTime timestamps
            if (incoming.getReceivedTime().isAfter(existing.getReceivedTime())) {

                // UPDATE FIELDS
                existing.setEventTime(incoming.getEventTime());
                existing.setReceivedTime(Instant.now());  // refresh update timestamp
                existing.setMachineId(incoming.getMachineId());
                existing.setDurationMs(incoming.getDurationMs());

                // DEFECT RULE: do NOT overwrite valid data with -1
                if (incoming.getDefectCount() != -1) {
                    existing.setDefectCount(incoming.getDefectCount());
                }

                existing.setPayloadHash(incoming.getPayloadHash());
                existing.setFactoryId(incoming.getFactoryId());
                existing.setLineId(incoming.getLineId());

                eventRepository.save(existing);
                response.setUpdated(response.getUpdated() + 1);

            } else {
                // OLDER UPDATE — IGNORE
                response.setDeduped(response.getDeduped() + 1);
            }
        }

        return response;
    }

    // VALIDATION RULES
    private String validate(EventRequestDto dto) {

        // Rule: duration 0 <= x <= 6 hours
        if (dto.getDurationMs() < 0 || dto.getDurationMs() > SIX_HOURS_MS) {
            return "INVALID_DURATION";
        }

        // Rule: eventTime cannot be > 15 minutes in future
        Instant now = Instant.now();
        if (dto.getEventTime().isAfter(now.plusMillis(FIFTEEN_MINUTES_MS))) {
            return "FUTURE_EVENT_TIME";
        }

        return null;
    }
}
