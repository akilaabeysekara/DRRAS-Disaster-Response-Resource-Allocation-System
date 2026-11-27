-- Progressive registration, households, disaster residency, and handover quantities.
-- Existing victim requests keep their contact details and become EXACT locations.
-- Existing distributions stay request-level. Existing ledger rows are unchanged.

ALTER TABLE `victim_request`
    MODIFY `contact_name` varchar(50) NULL,
    MODIFY `contact_number` varchar(20) NULL,
    MODIFY `location_id` binary(16) NULL,
    ADD COLUMN `location_accuracy` enum('APPROXIMATE','DISASTER_AREA','EXACT','UNKNOWN') NOT NULL DEFAULT 'EXACT',
    ADD CONSTRAINT `victim_request_location_accuracy` CHECK (
        (`location_accuracy` IN ('EXACT', 'APPROXIMATE') AND `location_id` IS NOT NULL)
        OR (`location_accuracy` IN ('UNKNOWN', 'DISASTER_AREA') AND `location_id` IS NULL)
    );

ALTER TABLE `victim_request_event`
    MODIFY `event_type` enum('CREATED','LOCATION_CHANGED','PERSON_LINKED','STATUS_CHANGED') NOT NULL;

ALTER TABLE `resource_movement`
    MODIFY `movement_type` enum('ADJUST','ALLOCATE','RECEIPT','RELEASE','RESERVE','WRITE_OFF') NOT NULL;

CREATE TABLE `person` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `name` varchar(100) NULL,
    `phone` varchar(20) NULL,
    `date_of_birth` date NULL,
    `approximate_age` int NULL,
    `notes` varchar(500) NULL,
    `identity_status` enum('DETAILS_PENDING','NEEDS_CORRECTION','UNDER_VERIFICATION','UNVERIFIED','VERIFIED') NOT NULL DEFAULT 'UNVERIFIED',
    PRIMARY KEY (`id`),
    KEY `IXperson_phone` (`phone`),
    CONSTRAINT `person_age_non_negative` CHECK (`approximate_age` IS NULL OR `approximate_age` >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `household` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `household_type` enum('FAMILY','SINGLE_PERSON') NOT NULL,
    `composition_status` enum('DETAILS_PENDING','NEEDS_CORRECTION','UNDER_VERIFICATION','UNVERIFIED','VERIFIED') NOT NULL DEFAULT 'UNVERIFIED',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `household_member` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `role` enum('CHILD','DEPENDENT','GUARDIAN','HEAD','PARENT','SPOUSE','UNACCOMPANIED') NOT NULL,
    `reason` enum('CORRECTION','JOINED','MOVED','REUNIFIED','SEPARATED','TEMPORARY_CARE') NOT NULL,
    `joined_at` datetime(6) NOT NULL,
    `left_at` datetime(6) NULL,
    `household_id` binary(16) NOT NULL,
    `person_id` binary(16) NOT NULL,
    `guardian_person_id` binary(16) NULL,
    `open_person_id` binary(16) GENERATED ALWAYS AS (CASE WHEN `left_at` IS NULL THEN `person_id` ELSE NULL END) STORED,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKhousehold_member_open_person` (`open_person_id`),
    KEY `FKhousehold_member_household` (`household_id`),
    KEY `FKhousehold_member_person` (`person_id`),
    KEY `FKhousehold_member_guardian` (`guardian_person_id`),
    CONSTRAINT `FKhousehold_member_household` FOREIGN KEY (`household_id`) REFERENCES `household` (`id`),
    CONSTRAINT `FKhousehold_member_person` FOREIGN KEY (`person_id`) REFERENCES `person` (`id`),
    CONSTRAINT `FKhousehold_member_guardian` FOREIGN KEY (`guardian_person_id`) REFERENCES `person` (`id`),
    CONSTRAINT `household_member_dates` CHECK (`left_at` IS NULL OR `left_at` >= `joined_at`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `verification_event` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `previous_status` enum('DETAILS_PENDING','NEEDS_CORRECTION','UNDER_VERIFICATION','UNVERIFIED','VERIFIED') NOT NULL,
    `new_status` enum('DETAILS_PENDING','NEEDS_CORRECTION','UNDER_VERIFICATION','UNVERIFIED','VERIFIED') NOT NULL,
    `note` varchar(500) NULL,
    `person_id` binary(16) NULL,
    `household_id` binary(16) NULL,
    `actor_id` binary(16) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKverification_event_person` (`person_id`),
    KEY `FKverification_event_household` (`household_id`),
    KEY `FKverification_event_actor` (`actor_id`),
    CONSTRAINT `FKverification_event_person` FOREIGN KEY (`person_id`) REFERENCES `person` (`id`),
    CONSTRAINT `FKverification_event_household` FOREIGN KEY (`household_id`) REFERENCES `household` (`id`),
    CONSTRAINT `FKverification_event_actor` FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`),
    CONSTRAINT `verification_event_one_subject` CHECK (
        (`person_id` IS NOT NULL AND `household_id` IS NULL)
        OR (`person_id` IS NULL AND `household_id` IS NOT NULL)
    )
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `request_person` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `role` enum('MEMBER','PRIMARY_CONTACT') NOT NULL,
    `victim_request_id` binary(16) NOT NULL,
    `person_id` binary(16) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKrequest_person` (`victim_request_id`, `person_id`),
    KEY `FKrequest_person_person` (`person_id`),
    CONSTRAINT `FKrequest_person_request` FOREIGN KEY (`victim_request_id`) REFERENCES `victim_request` (`id`),
    CONSTRAINT `FKrequest_person_person` FOREIGN KEY (`person_id`) REFERENCES `person` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `disaster_residency` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `residency` enum('NON_RESIDENT','RESIDENT','UNKNOWN') NOT NULL,
    `context` enum('DISPLACED','PERMANENT','STUDENT','TEMPORARY_WORKER','TOURIST','VISITING') NULL,
    `person_id` binary(16) NOT NULL,
    `disaster_event_id` binary(16) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKdisaster_residency` (`person_id`, `disaster_event_id`),
    KEY `FKdisaster_residency_disaster` (`disaster_event_id`),
    CONSTRAINT `FKdisaster_residency_person` FOREIGN KEY (`person_id`) REFERENCES `person` (`id`),
    CONSTRAINT `FKdisaster_residency_disaster` FOREIGN KEY (`disaster_event_id`) REFERENCES `disaster_event` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `residency_event` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `previous_residency` enum('NON_RESIDENT','RESIDENT','UNKNOWN') NULL,
    `new_residency` enum('NON_RESIDENT','RESIDENT','UNKNOWN') NOT NULL,
    `previous_context` enum('DISPLACED','PERMANENT','STUDENT','TEMPORARY_WORKER','TOURIST','VISITING') NULL,
    `new_context` enum('DISPLACED','PERMANENT','STUDENT','TEMPORARY_WORKER','TOURIST','VISITING') NULL,
    `person_id` binary(16) NOT NULL,
    `disaster_event_id` binary(16) NOT NULL,
    `actor_id` binary(16) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `FKresidency_event_person` (`person_id`),
    KEY `FKresidency_event_disaster` (`disaster_event_id`),
    KEY `FKresidency_event_actor` (`actor_id`),
    CONSTRAINT `FKresidency_event_person` FOREIGN KEY (`person_id`) REFERENCES `person` (`id`),
    CONSTRAINT `FKresidency_event_disaster` FOREIGN KEY (`disaster_event_id`) REFERENCES `disaster_event` (`id`),
    CONSTRAINT `FKresidency_event_actor` FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

ALTER TABLE `aid_distribution`
    ADD COLUMN `household_id` binary(16) NULL,
    ADD COLUMN `person_id` binary(16) NULL,
    ADD KEY `FKaid_distribution_household` (`household_id`),
    ADD KEY `FKaid_distribution_person` (`person_id`),
    ADD CONSTRAINT `FKaid_distribution_household` FOREIGN KEY (`household_id`) REFERENCES `household` (`id`),
    ADD CONSTRAINT `FKaid_distribution_person` FOREIGN KEY (`person_id`) REFERENCES `person` (`id`),
    ADD CONSTRAINT `aid_distribution_one_recipient` CHECK (`household_id` IS NULL OR `person_id` IS NULL);

ALTER TABLE `distribution_event`
    ADD COLUMN `actor_id` binary(16) NULL,
    ADD COLUMN `acknowledgement` enum('OFFICER_AUTHORIZED','RECIPIENT') NULL,
    ADD COLUMN `acknowledgement_reason` varchar(255) NULL,
    ADD KEY `FKdistribution_event_actor` (`actor_id`),
    ADD CONSTRAINT `FKdistribution_event_actor` FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`);

CREATE TABLE `distribution_line` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `planned_quantity` int NOT NULL,
    `delivered_quantity` int NOT NULL,
    `returned_quantity` int NOT NULL,
    `written_off_quantity` int NOT NULL,
    `reason` enum('DAMAGED','NONE','OTHER','RECIPIENT_REFUSED','SHORTAGE') NOT NULL,
    `distribution_id` binary(16) NOT NULL,
    `reservation_id` binary(16) NOT NULL,
    `resource_id` binary(16) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKdistribution_line_reservation` (`reservation_id`),
    KEY `FKdistribution_line_distribution` (`distribution_id`),
    KEY `FKdistribution_line_resource` (`resource_id`),
    CONSTRAINT `FKdistribution_line_distribution` FOREIGN KEY (`distribution_id`) REFERENCES `aid_distribution` (`id`),
    CONSTRAINT `FKdistribution_line_reservation` FOREIGN KEY (`reservation_id`) REFERENCES `resource_reservation` (`id`),
    CONSTRAINT `FKdistribution_line_resource` FOREIGN KEY (`resource_id`) REFERENCES `resource` (`id`),
    CONSTRAINT `distribution_line_quantities` CHECK (
        `planned_quantity` > 0
        AND `delivered_quantity` >= 0
        AND `returned_quantity` >= 0
        AND `written_off_quantity` >= 0
        AND `delivered_quantity` + `returned_quantity` + `written_off_quantity` = `planned_quantity`
    )
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
