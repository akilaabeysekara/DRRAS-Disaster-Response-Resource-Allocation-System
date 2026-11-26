-- Shelter occupancy workflow.
-- The preflight runs before any table change. MySQL commits DDL automatically, so a later
-- failure must not be the first time a column or check appears.
--
-- V6 stops when a shelter's stored occupancy does not match its resident rows, when either
-- number is negative, or when the resident rows exceed capacity. Fix those rows explicitly
-- and run V6 again. This migration does not lower occupancy, raise capacity, or delete residents.
--
-- Full diagnostic (read-only):
-- SELECT BIN_TO_UUID(s.id) AS shelter_id, s.name, s.capacity, s.current_occupancy, COUNT(r.id) AS residents
-- FROM shelter s
-- LEFT JOIN shelter_resident r ON r.shelter_id = s.id
-- GROUP BY s.id, s.name, s.capacity, s.current_occupancy
-- HAVING s.current_occupancy <> COUNT(r.id)
--     OR s.current_occupancy < 0
--     OR s.capacity < 0
--     OR COUNT(r.id) > s.capacity;

DROP PROCEDURE IF EXISTS shelter_v6_preflight;

DELIMITER $$

CREATE PROCEDURE shelter_v6_preflight()
BEGIN
    DECLARE offender_count INT DEFAULT 0;
    DECLARE first_id VARCHAR(36);
    DECLARE first_occupancy INT;
    DECLARE first_residents INT;
    DECLARE first_capacity INT;
    DECLARE diagnostic VARCHAR(128);

    SELECT COUNT(*) INTO offender_count
    FROM (
        SELECT s.id
        FROM shelter s
        LEFT JOIN shelter_resident r ON r.shelter_id = s.id
        GROUP BY s.id, s.capacity, s.current_occupancy
        HAVING s.current_occupancy <> COUNT(r.id)
            OR s.current_occupancy < 0
            OR s.capacity < 0
            OR COUNT(r.id) > s.capacity
    ) offenders;

    IF offender_count > 0 THEN
        SELECT BIN_TO_UUID(s.id), s.current_occupancy, COUNT(r.id), s.capacity
            INTO first_id, first_occupancy, first_residents, first_capacity
        FROM shelter s
        LEFT JOIN shelter_resident r ON r.shelter_id = s.id
        GROUP BY s.id, s.capacity, s.current_occupancy
        HAVING s.current_occupancy <> COUNT(r.id)
            OR s.current_occupancy < 0
            OR s.capacity < 0
            OR COUNT(r.id) > s.capacity
        ORDER BY s.id
        LIMIT 1;

        SET diagnostic = LEFT(CONCAT(
            'V6 blocked: ', offender_count,
            ' shelter(s). First ', first_id,
            ' occ ', first_occupancy,
            ' residents ', first_residents,
            ' cap ', first_capacity
        ), 128);

        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = diagnostic;
    END IF;
END$$

DELIMITER ;

CALL shelter_v6_preflight();

DROP PROCEDURE IF EXISTS shelter_v6_preflight;

ALTER TABLE `shelter`
    ADD COLUMN `status` enum('CLOSED','OPEN','SUSPENDED') NOT NULL DEFAULT 'OPEN',
    ADD COLUMN `facilities` varchar(500) NULL;

ALTER TABLE `shelter_resident`
    ADD COLUMN `people_count` int NOT NULL DEFAULT 1,
    ADD COLUMN `status` enum('CHECKED_IN','CHECKED_OUT','TRANSFERRED') NOT NULL DEFAULT 'CHECKED_IN',
    ADD COLUMN `check_out_time` datetime(6) NULL,
    ADD COLUMN `victim_request_id` binary(16) NULL,
    ADD KEY `FKshelter_resident_request` (`victim_request_id`),
    ADD CONSTRAINT `FKshelter_resident_request` FOREIGN KEY (`victim_request_id`) REFERENCES `victim_request` (`id`);

UPDATE `shelter_resident`
SET `people_count` = 1,
    `status` = 'CHECKED_IN',
    `check_out_time` = NULL,
    `victim_request_id` = NULL;

CREATE TABLE `shelter_event` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `event_type` enum('CLOSED','MIGRATED','OPENED','REGISTERED','REOPENED','SUSPENDED','UPDATED') NOT NULL,
    `message` varchar(500) NOT NULL,
    `shelter_id` binary(16) NOT NULL,
    `actor_id` binary(16) NULL,
    PRIMARY KEY (`id`),
    KEY `FKshelter_event_shelter` (`shelter_id`),
    KEY `FKshelter_event_actor` (`actor_id`),
    CONSTRAINT `FKshelter_event_shelter` FOREIGN KEY (`shelter_id`) REFERENCES `shelter` (`id`),
    CONSTRAINT `FKshelter_event_actor` FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

INSERT INTO `shelter_event` (`id`, `created_at`, `updated_at`, `event_type`, `message`, `shelter_id`, `actor_id`)
SELECT
    UUID_TO_BIN(UUID()),
    NOW(6),
    NOW(6),
    'MIGRATED',
    CONCAT(
        'Migrated. Previous occupancy was ', s.current_occupancy,
        '. Resident records account for ',
        (SELECT COUNT(*) FROM shelter_resident r WHERE r.shelter_id = s.id),
        '. Previous capacity was ', s.capacity, '.'
    ),
    s.id,
    NULL
FROM shelter s;

CREATE TABLE `shelter_resident_event` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `event_type` enum('CHECKED_IN','CHECKED_OUT','TRANSFERRED') NOT NULL,
    `message` varchar(500) NOT NULL,
    `shelter_resident_id` binary(16) NOT NULL,
    `shelter_id` binary(16) NOT NULL,
    `actor_id` binary(16) NULL,
    PRIMARY KEY (`id`),
    KEY `FKshelter_resident_event_stay` (`shelter_resident_id`),
    KEY `FKshelter_resident_event_shelter` (`shelter_id`),
    KEY `FKshelter_resident_event_actor` (`actor_id`),
    CONSTRAINT `FKshelter_resident_event_stay` FOREIGN KEY (`shelter_resident_id`) REFERENCES `shelter_resident` (`id`),
    CONSTRAINT `FKshelter_resident_event_shelter` FOREIGN KEY (`shelter_id`) REFERENCES `shelter` (`id`),
    CONSTRAINT `FKshelter_resident_event_actor` FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

ALTER TABLE `shelter`
    ADD CONSTRAINT `shelter_capacity_non_negative` CHECK (`capacity` >= 0),
    ADD CONSTRAINT `shelter_occupancy_non_negative` CHECK (`current_occupancy` >= 0),
    ADD CONSTRAINT `shelter_occupancy_within_capacity` CHECK (`current_occupancy` <= `capacity`);

ALTER TABLE `shelter_resident`
    ADD CONSTRAINT `shelter_resident_people_positive` CHECK (`people_count` > 0);
