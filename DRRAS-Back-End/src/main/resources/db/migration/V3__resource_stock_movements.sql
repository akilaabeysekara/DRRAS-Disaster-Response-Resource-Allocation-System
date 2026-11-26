-- Reservation holds and the stock ledger. Existing on-hand quantities stay unchanged.
-- quantity_reserved starts at zero, so no stock is held until a reservation is recorded.

ALTER TABLE `inventory`
    ADD COLUMN `quantity_reserved` int NOT NULL DEFAULT 0,
    ADD CONSTRAINT `inventory_stock_non_negative` CHECK (
        `quantity_available` >= 0
        AND `quantity_reserved` >= 0
        AND `quantity_reserved` <= `quantity_available`
    );

CREATE TABLE `resource_reservation` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `quantity` int NOT NULL,
    `status` enum('ACTIVE','ALLOCATED','CANCELLED') NOT NULL,
    `inventory_id` binary(16) NOT NULL,
    `victim_request_id` binary(16) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKreservation_inventory` (`inventory_id`),
    KEY `FKreservation_victim_request` (`victim_request_id`),
    CONSTRAINT `FKreservation_inventory` FOREIGN KEY (`inventory_id`) REFERENCES `inventory` (`id`),
    CONSTRAINT `FKreservation_victim_request` FOREIGN KEY (`victim_request_id`) REFERENCES `victim_request` (`id`),
    CONSTRAINT `reservation_quantity_positive` CHECK (`quantity` > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `resource_movement` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `movement_type` enum('ADJUST','ALLOCATE','RECEIPT','RELEASE','RESERVE') NOT NULL,
    `quantity` int NOT NULL,
    `quantity_available_after` int NOT NULL,
    `quantity_reserved_after` int NOT NULL,
    `inventory_id` binary(16) NOT NULL,
    `victim_request_id` binary(16) NULL,
    `reservation_id` binary(16) NULL,
    PRIMARY KEY (`id`),
    KEY `FKmovement_inventory` (`inventory_id`),
    KEY `FKmovement_victim_request` (`victim_request_id`),
    KEY `FKmovement_reservation` (`reservation_id`),
    CONSTRAINT `FKmovement_inventory` FOREIGN KEY (`inventory_id`) REFERENCES `inventory` (`id`),
    CONSTRAINT `FKmovement_victim_request` FOREIGN KEY (`victim_request_id`) REFERENCES `victim_request` (`id`),
    CONSTRAINT `FKmovement_reservation` FOREIGN KEY (`reservation_id`) REFERENCES `resource_reservation` (`id`),
    CONSTRAINT `movement_quantity_positive` CHECK (`quantity` > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
