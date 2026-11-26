-- Donation verification and aid delivery. Existing donations start pending.
-- Existing distributions start allocated and are not treated as delivered.

ALTER TABLE `donation`
    ADD COLUMN `status` enum('PENDING','REJECTED','VERIFIED') NOT NULL DEFAULT 'PENDING';

ALTER TABLE `donation_item`
    ADD COLUMN `inventory_id` binary(16) NULL,
    ADD KEY `FKdonation_item_inventory` (`inventory_id`),
    ADD CONSTRAINT `FKdonation_item_inventory` FOREIGN KEY (`inventory_id`) REFERENCES `inventory` (`id`);

ALTER TABLE `donation_payment`
    ADD CONSTRAINT `UKdonation_payment_reference` UNIQUE (`transaction_reference`);

ALTER TABLE `aid_distribution`
    ADD COLUMN `status` enum('ALLOCATED','CANCELLED','CONFIRMED','DELIVERED','DISPATCHED') NOT NULL DEFAULT 'ALLOCATED';

CREATE TABLE `donation_event` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `event_type` enum('REGISTERED','REJECTED','STOCK_RECEIVED','VERIFIED') NOT NULL,
    `message` varchar(500) NOT NULL,
    `donation_id` binary(16) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKdonation_event_donation` (`donation_id`),
    CONSTRAINT `FKdonation_event_donation` FOREIGN KEY (`donation_id`) REFERENCES `donation` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `distribution_event` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `event_type` enum('ALLOCATED','CANCELLED','CONFIRMED','DELIVERED','DISPATCHED') NOT NULL,
    `message` varchar(500) NOT NULL,
    `distribution_id` binary(16) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKdistribution_event_distribution` (`distribution_id`),
    CONSTRAINT `FKdistribution_event_distribution` FOREIGN KEY (`distribution_id`) REFERENCES `aid_distribution` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `aid_distribution_reservation` (
    `distribution_id` binary(16) NOT NULL,
    `reservation_id` binary(16) NOT NULL,
    PRIMARY KEY (`distribution_id`, `reservation_id`),
    KEY `FKdistribution_reservation_reservation` (`reservation_id`),
    CONSTRAINT `FKdistribution_reservation_distribution` FOREIGN KEY (`distribution_id`) REFERENCES `aid_distribution` (`id`),
    CONSTRAINT `FKdistribution_reservation_reservation` FOREIGN KEY (`reservation_id`) REFERENCES `resource_reservation` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
