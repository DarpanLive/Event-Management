package com.darpan.Event.Management.Repository;

import com.darpan.Event.Management.Entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<EventEntity, Long> {

    Optional<EventEntity> findByEventId(String eventId);

    // ======================================================
    // 1. MACHINE STATS (Corrected for JDK 11 compatibility)
    // ======================================================

    // Case 1: All
    @Query("SELECT COUNT(e), " +
            "SUM(CASE WHEN e.defectCount = -1 THEN 0 ELSE e.defectCount END) " +
            "FROM EventEntity e " +
            "WHERE e.machineId = :machineId")
    List<Object[]> fetchStatsAll(@Param("machineId") String machineId);

    // Case 2: Start inclusive
    @Query("SELECT COUNT(e), " +
            "SUM(CASE WHEN e.defectCount = -1 THEN 0 ELSE e.defectCount END) " +
            "FROM EventEntity e " +
            "WHERE e.machineId = :machineId " +
            "AND e.eventTime >= :start")
    List<Object[]> fetchStatsFrom(@Param("machineId") String machineId,
                                  @Param("start") Instant start);

    // Case 3: End exclusive
    @Query("SELECT COUNT(e), " +
            "SUM(CASE WHEN e.defectCount = -1 THEN 0 ELSE e.defectCount END) " +
            "FROM EventEntity e " +
            "WHERE e.machineId = :machineId " +
            "AND e.eventTime < :end")
    List<Object[]> fetchStatsTo(@Param("machineId") String machineId,
                                @Param("end") Instant end);

    // Case 4: [start, end)
    @Query("SELECT COUNT(e), " +
            "SUM(CASE WHEN e.defectCount = -1 THEN 0 ELSE e.defectCount END) " +
            "FROM EventEntity e " +
            "WHERE e.machineId = :machineId " +
            "AND e.eventTime >= :start " +
            "AND e.eventTime < :end")
    List<Object[]> fetchStatsBetween(@Param("machineId") String machineId,
                                     @Param("start") Instant start,
                                     @Param("end") Instant end);


    // ======================================================
    // 2. TOP DEFECT LINES (Corrected for JDK 11 compatibility)
    // ======================================================

    @Query("SELECT e.lineId, " +
            "SUM(CASE WHEN e.defectCount = -1 THEN 0 ELSE e.defectCount END), " +
            "COUNT(e) " +
            "FROM EventEntity e " +
            "WHERE e.factoryId = :factoryId " +
            "GROUP BY e.lineId " +
            "ORDER BY SUM(CASE WHEN e.defectCount <> -1 THEN e.defectCount ELSE 0 END) DESC")
    List<Object[]> fetchTopLinesAll(@Param("factoryId") String factoryId);

    @Query("SELECT e.lineId, " +
            "SUM(CASE WHEN e.defectCount = -1 THEN 0 ELSE e.defectCount END), " +
            "COUNT(e) " +
            "FROM EventEntity e " +
            "WHERE e.factoryId = :factoryId " +
            "AND e.eventTime >= :start " +
            "GROUP BY e.lineId " +
            "ORDER BY SUM(CASE WHEN e.defectCount <> -1 THEN e.defectCount ELSE 0 END) DESC")
    List<Object[]> fetchTopLinesFrom(@Param("factoryId") String factoryId,
                                     @Param("start") Instant start);

    @Query("SELECT e.lineId, " +
            "SUM(CASE WHEN e.defectCount = -1 THEN 0 ELSE e.defectCount END), " +
            "COUNT(e) " +
            "FROM EventEntity e " +
            "WHERE e.factoryId = :factoryId " +
            "AND e.eventTime < :end " +                       // END EXCLUSIVE
            "GROUP BY e.lineId " +
            "ORDER BY SUM(CASE WHEN e.defectCount <> -1 THEN e.defectCount ELSE 0 END) DESC")
    List<Object[]> fetchTopLinesTo(@Param("factoryId") String factoryId,
                                   @Param("end") Instant end);

    @Query("SELECT e.lineId, " +
            "SUM(CASE WHEN e.defectCount = -1 THEN 0 ELSE e.defectCount END), " +
            "COUNT(e) " +
            "FROM EventEntity e " +
            "WHERE e.factoryId = :factoryId " +
            "AND e.eventTime >= :start " +
            "AND e.eventTime < :end " +                       // [start, end)
            "GROUP BY e.lineId " +
            "ORDER BY SUM(CASE WHEN e.defectCount <> -1 THEN e.defectCount ELSE 0 END) DESC")
    List<Object[]> fetchTopLinesBetween(@Param("factoryId") String factoryId,
                                        @Param("start") Instant start,
                                        @Param("end") Instant end);
}
