package com.darpan.Event.Management.Entity;



import lombok.*;

import javax.persistence.*;
import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Entity
@Table(name = "events", uniqueConstraints = {
        @UniqueConstraint(columnNames = "eventId")
})
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String eventId;

    @Column(nullable = false)
    private Instant eventTime;

    @Column(nullable = false)
    private Instant receivedTime;

    @Column(nullable = false)
    private String machineId;

    @Column(nullable = false)
    private Integer durationMs;

    @Column(nullable = false)
    private Integer defectCount;

    @Column(nullable = false, length = 128)
    private String payloadHash;

    @Column(nullable = false)
    private String factoryId;

    @Column(nullable = false)
    private String lineId;

    @Version
    private Long version;
}
