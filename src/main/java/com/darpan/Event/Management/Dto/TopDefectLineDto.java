package com.darpan.Event.Management.Dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class TopDefectLineDto {

    private String lineId;

    private long totalDefects;

    private long eventCount;

    private double defectsPercent;
}
