package com.darpan.Event.Management.Dto.ResponseDto;


import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class EventBatchResponseDto {

    private int accepted;
    private int deduped;
    private int updated;
    private int rejected;

    private List<RejectionInfo> rejections = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RejectionInfo {
        private String eventId;
        private String reason;
    }
}
