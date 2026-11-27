-- Geographical locations, victim pin provenance, and reserved zone/inventory columns.
-- Existing victim pins, accuracies, and contact details are not rewritten.
-- victim_request_event.actor_id stays nullable: a public registration has no officer.
-- A staff correction cannot be stored without an officer.
-- geo_location_event.actor_id is mandatory: catalogue edits are always authenticated.

ALTER TABLE `geo_location`
    ADD CONSTRAINT `geo_location_latitude_range` CHECK (`latitude` >= -90 AND `latitude` <= 90),
    ADD CONSTRAINT `geo_location_longitude_range` CHECK (`longitude` >= -180 AND `longitude` <= 180),
    ADD INDEX `idx_geo_location_lat_lng` (`latitude`, `longitude`),
    ADD INDEX `idx_geo_location_district_province` (`district`, `province`);

CREATE TABLE `geo_location_event` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `previous_latitude` double NOT NULL,
    `previous_longitude` double NOT NULL,
    `previous_address` varchar(255) NOT NULL,
    `previous_district` varchar(100) NOT NULL,
    `previous_province` varchar(100) NOT NULL,
    `new_latitude` double NOT NULL,
    `new_longitude` double NOT NULL,
    `new_address` varchar(255) NOT NULL,
    `new_district` varchar(100) NOT NULL,
    `new_province` varchar(100) NOT NULL,
    `reason` varchar(255) NOT NULL,
    `geo_location_id` binary(16) NOT NULL,
    `actor_id` binary(16) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKgeo_location_event_location` (`geo_location_id`),
    KEY `FKgeo_location_event_actor` (`actor_id`),
    CONSTRAINT `FKgeo_location_event_location` FOREIGN KEY (`geo_location_id`) REFERENCES `geo_location` (`id`),
    CONSTRAINT `FKgeo_location_event_actor` FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`),
    CONSTRAINT `geo_location_event_previous_latitude` CHECK (`previous_latitude` >= -90 AND `previous_latitude` <= 90),
    CONSTRAINT `geo_location_event_previous_longitude` CHECK (`previous_longitude` >= -180 AND `previous_longitude` <= 180),
    CONSTRAINT `geo_location_event_new_latitude` CHECK (`new_latitude` >= -90 AND `new_latitude` <= 90),
    CONSTRAINT `geo_location_event_new_longitude` CHECK (`new_longitude` >= -180 AND `new_longitude` <= 180)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

ALTER TABLE `victim_request`
    ADD COLUMN `capture_source` enum('DEVICE_GPS','MANUAL_MAP') NULL,
    ADD CONSTRAINT `victim_request_capture_source` CHECK (
        `capture_source` IS NULL OR `location_id` IS NOT NULL
    ),
    ADD INDEX `idx_victim_request_map` (`disaster_event_id`, `location_accuracy`, `status`);

ALTER TABLE `victim_request_event`
    ADD COLUMN `change_kind` enum('INITIAL_CAPTURE','STAFF_CORRECTION') NULL,
    ADD COLUMN `previous_latitude` double NULL,
    ADD COLUMN `previous_longitude` double NULL,
    ADD COLUMN `new_latitude` double NULL,
    ADD COLUMN `new_longitude` double NULL,
    ADD COLUMN `previous_accuracy` enum('APPROXIMATE','DISASTER_AREA','EXACT','UNKNOWN') NULL,
    ADD COLUMN `new_accuracy` enum('APPROXIMATE','DISASTER_AREA','EXACT','UNKNOWN') NULL,
    ADD COLUMN `capture_source` enum('DEVICE_GPS','MANUAL_MAP') NULL,
    ADD COLUMN `reason` varchar(255) NULL,
    ADD CONSTRAINT `victim_request_event_staff_actor` CHECK (
        `change_kind` IS NULL
        OR `change_kind` <> 'STAFF_CORRECTION'
        OR `actor_id` IS NOT NULL
    );

ALTER TABLE `disaster_zone`
    ADD COLUMN `boundary_geojson` json NULL;

CREATE TABLE `zone_risk_event` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `previous_level` enum('UNASSESSED','LOW','MEDIUM','HIGH','CRITICAL') NULL,
    `new_level` enum('UNASSESSED','LOW','MEDIUM','HIGH','CRITICAL') NOT NULL,
    `calculated_score` double NULL,
    `override_score` double NULL,
    `source` enum('CALCULATED','MANUAL') NOT NULL,
    `reason` varchar(500) NULL,
    `disaster_zone_id` binary(16) NOT NULL,
    `actor_id` binary(16) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_zone_risk_event_zone` (`disaster_zone_id`, `created_at`),
    KEY `FKzone_risk_event_actor` (`actor_id`),
    CONSTRAINT `FKzone_risk_event_zone` FOREIGN KEY (`disaster_zone_id`) REFERENCES `disaster_zone` (`id`),
    CONSTRAINT `FKzone_risk_event_actor` FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`),
    CONSTRAINT `zone_risk_event_manual_reason` CHECK (
        `source` <> 'MANUAL' OR (`reason` IS NOT NULL AND CHAR_LENGTH(`reason`) > 0)
    )
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

ALTER TABLE `inventory`
    ADD COLUMN `location_id` binary(16) NULL,
    ADD KEY `FKinventory_location` (`location_id`),
    ADD CONSTRAINT `FKinventory_location` FOREIGN KEY (`location_id`) REFERENCES `geo_location` (`id`);
