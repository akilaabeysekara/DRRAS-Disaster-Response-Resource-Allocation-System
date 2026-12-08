-- An aid package can be carried by one response team at a time.
-- The team is free for another package only after that assignment is completed or cancelled.

CREATE TABLE `team_package_assignment` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `package_count` int NOT NULL,
    `status` enum('ASSIGNED','COMPLETED','CANCELLED') NOT NULL,
    `notes` varchar(1000) NULL,
    `aid_package_id` binary(16) NOT NULL,
    `rescue_team_id` binary(16) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `IXteam_package_team_status` (`rescue_team_id`, `status`),
    KEY `IXteam_package_package` (`aid_package_id`),
    CONSTRAINT `team_package_count_positive` CHECK (`package_count` > 0),
    CONSTRAINT `FKteam_package_package` FOREIGN KEY (`aid_package_id`) REFERENCES `aid_package` (`id`),
    CONSTRAINT `FKteam_package_team` FOREIGN KEY (`rescue_team_id`) REFERENCES `rescue_team` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
