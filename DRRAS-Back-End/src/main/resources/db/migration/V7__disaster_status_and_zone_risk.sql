-- Disaster status and zone risk inputs.
-- Runs after V3–V6. Those migrations do not change disaster_event.active or the binary(16) keys.
-- Status is backfilled from the stored active flag. Severity, affected population, and
-- vulnerability stay null: those values are not present in the existing rows.
-- The zone risk score is not stored.

ALTER TABLE `disaster_event`
    ADD COLUMN `severity` enum('HIGH','LOW','MEDIUM') NULL,
    ADD COLUMN `status` enum('ACTIVE','CONTAINED','DISMISSED','RESOLVED','UNVERIFIED') NULL,
    ADD COLUMN `end_time` datetime(6) NULL;

UPDATE `disaster_event`
SET `status` = CASE WHEN `active` = 1 THEN 'ACTIVE' ELSE 'RESOLVED' END,
    `end_time` = CASE WHEN `active` = 1 THEN NULL ELSE `updated_at` END;

CREATE TABLE `disaster_event_history` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `event_type` enum('ACTIVATED','CONTAINED','DISMISSED','MIGRATED','REGISTERED','REOPENED','RESOLVED','UPDATED') NOT NULL,
    `message` varchar(500) NOT NULL,
    `disaster_event_id` binary(16) NOT NULL,
    `actor_id` binary(16) NULL,
    PRIMARY KEY (`id`),
    KEY `FKdisaster_event_history_event` (`disaster_event_id`),
    KEY `FKdisaster_event_history_actor` (`actor_id`),
    CONSTRAINT `FKdisaster_event_history_event` FOREIGN KEY (`disaster_event_id`) REFERENCES `disaster_event` (`id`),
    CONSTRAINT `FKdisaster_event_history_actor` FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

INSERT INTO `disaster_event_history` (
    `id`, `created_at`, `updated_at`, `event_type`, `message`, `disaster_event_id`, `actor_id`
)
SELECT
    UUID_TO_BIN(UUID()),
    NOW(6),
    NOW(6),
    'MIGRATED',
    CONCAT('Migrated. Previous active flag was ', IF(`active` = 1, '1', '0'), '.'),
    `id`,
    NULL
FROM `disaster_event`;

ALTER TABLE `disaster_event`
    MODIFY COLUMN `status` enum('ACTIVE','CONTAINED','DISMISSED','RESOLVED','UNVERIFIED') NOT NULL,
    DROP COLUMN `active`,
    ADD KEY `idx_disaster_event_status` (`status`);

ALTER TABLE `disaster_zone`
    ADD COLUMN `affected_population` int NULL,
    ADD COLUMN `vulnerability_level` enum('HIGH','LOW','MEDIUM') NULL,
    ADD CONSTRAINT `disaster_zone_population_non_negative`
        CHECK (`affected_population` IS NULL OR `affected_population` >= 0);

CREATE TABLE `victim_request_event` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `event_type` enum('CREATED','STATUS_CHANGED') NOT NULL,
    `message` varchar(500) NOT NULL,
    `victim_request_id` binary(16) NOT NULL,
    `actor_id` binary(16) NULL,
    PRIMARY KEY (`id`),
    KEY `FKvictim_request_event_request` (`victim_request_id`),
    KEY `FKvictim_request_event_actor` (`actor_id`),
    CONSTRAINT `FKvictim_request_event_request` FOREIGN KEY (`victim_request_id`) REFERENCES `victim_request` (`id`),
    CONSTRAINT `FKvictim_request_event_actor` FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
