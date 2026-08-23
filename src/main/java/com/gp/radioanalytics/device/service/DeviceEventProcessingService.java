package com.gp.radioanalytics.device.service;

import com.gp.radioanalytics.device.eventlog.domain.DeviceEventLog;
import com.gp.radioanalytics.device.snapshot.domain.DeviceSnapshot;
import com.gp.radioanalytics.device.eventlog.repository.DeviceEventLogRepository;
import com.gp.radioanalytics.device.snapshot.repository.DeviceSnapshotRepository;
import com.gp.radioanalytics.enums.EntityType;
import com.gp.radioanalytics.enums.EventType;
import com.gp.radioanalytics.kafka.event.DeviceEvent;
import com.gp.radioanalytics.kafka.processedevent.service.ProcessedEventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceEventProcessingService {
	private final ProcessedEventService processedEventService;
	private final DeviceEventLogRepository deviceEventLogRepository;
	private final DeviceSnapshotRepository deviceSnapshotRepository;

	@Transactional
	public void process(DeviceEvent event) {
		var processed = processedEventService.markAsProcessed(event.eventId(), EntityType.DEVICE.name(), OffsetDateTime.now());

		if (!processed) {
			log.info("Event {} already processed, skipping", event.eventId());
			return;
		}

		deviceEventLogRepository.save(toEventLog(event));

		var isNewerThanSnapshot = deviceSnapshotRepository.findById(event.deviceId())
			.map(snapshot -> event.producedAt().isAfter(snapshot.getLastEventProducedAt()))
			.orElse(true);

		if(isNewerThanSnapshot) {
			DeviceSnapshot deviceSnapshot = toSnapshot(event);
			if (event.eventType() == EventType.DELETE) {
				deviceSnapshot.setDeleted(true);
				deviceSnapshot.setDeletedAt(event.producedAt());
			}
			deviceSnapshotRepository.save(deviceSnapshot);
		}

		log.info("Event {} processed successfully", event.eventId());
	}

	private DeviceEventLog toEventLog(DeviceEvent event) {
		return DeviceEventLog.builder()
			.eventId(event.eventId())
			.eventType(event.eventType().name())
			.deviceId(event.deviceId())
			.name(event.name())
			.deviceTypeId(event.deviceTypeId())
			.serialNumber(event.serialNumber())
			.description(event.description())
			.installationDate(event.installationDate())
			.deviceStatus(event.deviceStatus())
			.decommissionDate(event.decommissionDate())
			.organizationId(event.organizationId())
			.departmentId(event.departmentId())
			.deviceCreatedAt(event.createdAt())
			.deviceUpdatedAt(event.updatedAt())
			.producedAt(event.producedAt())
			.build();
	}

	private DeviceSnapshot toSnapshot(DeviceEvent event) {
		return DeviceSnapshot.builder()
			.deviceId(event.deviceId())
			.name(event.name())
			.deviceTypeId(event.deviceTypeId())
			.serialNumber(event.serialNumber())
			.description(event.description())
			.installationDate(event.installationDate())
			.deviceStatus(event.deviceStatus())
			.decommissionDate(event.decommissionDate())
			.organizationId(event.organizationId())
			.departmentId(event.departmentId())
			.deviceCreatedAt(event.createdAt())
			.deviceUpdatedAt(event.updatedAt())
			.lastEventId(event.eventId())
			.lastEventType(event.eventType().name())
			.lastEventProducedAt(event.producedAt())
			.build();
	}
}
