-- Team capacity and the missions that commit a request's stock.
-- Existing teams stay available with room for one person until an officer sets a real capacity.

ALTER TABLE `rescue_team`
    ADD COLUMN `available` bit(1) NOT NULL DEFAULT 1,
    ADD COLUMN `capacity` int NOT NULL DEFAULT 1,
    ADD CONSTRAINT `rescue_team_capacity_positive` CHECK (`capacity` > 0);

CREATE TABLE `rescue_mission_reservation` (
    `rescue_mission_id` binary(16) NOT NULL,
    `reservation_id` binary(16) NOT NULL,
    PRIMARY KEY (`rescue_mission_id`, `reservation_id`),
    KEY `FKmission_reservation_reservation` (`reservation_id`),
    CONSTRAINT `FKmission_reservation_mission` FOREIGN KEY (`rescue_mission_id`) REFERENCES `rescue_mission` (`id`),
    CONSTRAINT `FKmission_reservation_reservation` FOREIGN KEY (`reservation_id`) REFERENCES `resource_reservation` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
