package com.gp.radioanalytics.kafka.processedevent.repository;

import com.gp.radioanalytics.kafka.processedevent.domain.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, UUID> {
	@Modifying
	@Query(value = """
    INSERT INTO radio_analytics.processed_event (event_id, entity_type, processed_at)
    VALUES (:eventId, :entityType, :processedAt)
    ON CONFLICT (event_id) DO NOTHING
    """, nativeQuery = true)
	int insertIfAbsent(@Param("eventId") UUID eventId, @Param("entityType") String entityType, @Param("processedAt") OffsetDateTime processedAt);
}
