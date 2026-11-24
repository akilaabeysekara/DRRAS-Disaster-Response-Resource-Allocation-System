-- V1: baseline schema.
-- Snapshot of the schema Hibernate generated from the entities before Flyway was introduced
-- (verified with ddl-auto=validate). Constraint names are the Hibernate-generated ones.
-- Never edit this file after it has been applied; add a new versioned migration instead.


CREATE TABLE `geo_location` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `address` varchar(255) NOT NULL,
  `district` varchar(100) NOT NULL,
  `latitude` double NOT NULL,
  `longitude` double NOT NULL,
  `province` varchar(100) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `users` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `active` bit(1) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `role` varchar(20) NOT NULL,
  `username` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  UNIQUE KEY `UKr43af9ap4edm43mmtq01oddj6` (`username`),
  CONSTRAINT `users_chk_1` CHECK ((`role` in (_utf8mb4'ADMIN',_utf8mb4'OFFICER',_utf8mb4'PUBLIC')))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `donor` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `email` varchar(100) NOT NULL,
  `name` varchar(100) NOT NULL,
  `phone` varchar(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKjk6fyhoq0e5kkhgo92prumblw` (`email`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `resource` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `name` varchar(100) NOT NULL,
  `type` enum('BLANKETS','CLOTHES','EMERGENCY_KIT','FIRST_AID_KIT','FOOD','HYGIENE_KIT','MEDICINE_KIT','OTHER','SHELTER_SUPPLIES','WATER') NOT NULL,
  `unit` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `aid_package` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `description` text,
  `name` varchar(100) NOT NULL,
  `aid_package_type` enum('BLANKETS','CLOTHES','EMERGENCY_KIT','FIRST_AID_KIT','FOOD','HYGIENE_KIT','MEDICINE_KIT','OTHER','SHELTER_SUPPLIES','WATER') NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `rescue_team` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `organization` varchar(100) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `team_name` varchar(100) NOT NULL,
  `team_type` enum('FIRE_RESCUE','MEDICAL','MILITARY','NGO','POLICE','VOLUNTEER') NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `disaster_event` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `active` bit(1) NOT NULL,
  `description` text NOT NULL,
  `disaster_type` enum('EARTHQUAKE','FIRE','FLOOD','LANDSLIDE','OTHER','STORM','TSUNAMI') NOT NULL,
  `start_time` datetime(6) NOT NULL,
  `location_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKc2oykiflv6spcdje7ajybcyd9` (`location_id`),
  CONSTRAINT `FKc2oykiflv6spcdje7ajybcyd9` FOREIGN KEY (`location_id`) REFERENCES `geo_location` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `disaster_zone` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `zone_name` varchar(255) NOT NULL,
  `disaster_event_id` varchar(255) NOT NULL,
  `location_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKl78amtl7fcfykqiddj4qko3xs` (`disaster_event_id`),
  KEY `FKn7wdd97nlsrrxkpl9b4jsw57b` (`location_id`),
  CONSTRAINT `FKl78amtl7fcfykqiddj4qko3xs` FOREIGN KEY (`disaster_event_id`) REFERENCES `disaster_event` (`id`),
  CONSTRAINT `FKn7wdd97nlsrrxkpl9b4jsw57b` FOREIGN KEY (`location_id`) REFERENCES `geo_location` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `alert` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `active` bit(1) NOT NULL,
  `message` text NOT NULL,
  `severity` enum('CRITICAL','HIGH','LOW','MEDIUM') NOT NULL,
  `title` varchar(100) NOT NULL,
  `disaster_event_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKjv4y48rybhds6d1m1ncckmoic` (`disaster_event_id`),
  CONSTRAINT `FKjv4y48rybhds6d1m1ncckmoic` FOREIGN KEY (`disaster_event_id`) REFERENCES `disaster_event` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `damage_report` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `affected_facilities` varchar(255) NOT NULL,
  `damage_type` enum('AGRICULTURE','BRIDGE','COMMERCIAL','COMMUNICATION','ELECTRICITY','HOUSING','INFRASTRUCTURE','OTHER','ROAD','WATER_SUPPLY') NOT NULL,
  `description` text NOT NULL,
  `estimated_cost` double NOT NULL,
  `disaster_event_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK4tnpc42daq82voj6l5eg9a65b` (`disaster_event_id`),
  CONSTRAINT `FK4tnpc42daq82voj6l5eg9a65b` FOREIGN KEY (`disaster_event_id`) REFERENCES `disaster_event` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `victim_request` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `assistance_type` enum('BASIC_NEEDS','EVACUATION','MEDICAL','OTHER','RESCUE','SHELTER','TRANSPORT') NOT NULL,
  `victim_condition` enum('CRITICAL','DECEASED','INJURED','STABLE') NOT NULL,
  `contact_name` varchar(50) NOT NULL,
  `contact_number` varchar(20) NOT NULL,
  `description` text NOT NULL,
  `emergency_type` enum('EARTHQUAKE','FIRE','FLOOD','LANDSLIDE','OTHER','STORM','TSUNAMI') NOT NULL,
  `number_of_people` int NOT NULL,
  `priority_level` enum('CRITICAL','HIGH','LOW','MEDIUM') NOT NULL,
  `severity_score` double DEFAULT NULL,
  `status` enum('ASSIGNED','CANCELLED','COMPLETED','IN_PROGRESS','PENDING') NOT NULL,
  `disaster_event_id` varchar(255) NOT NULL,
  `location_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKbur707obgyeh2wxdpsxnt83h7` (`disaster_event_id`),
  KEY `FKckun92bg65sep3ettl01ogi0a` (`location_id`),
  CONSTRAINT `FKbur707obgyeh2wxdpsxnt83h7` FOREIGN KEY (`disaster_event_id`) REFERENCES `disaster_event` (`id`),
  CONSTRAINT `FKckun92bg65sep3ettl01ogi0a` FOREIGN KEY (`location_id`) REFERENCES `geo_location` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `weather_data` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `humidity` double DEFAULT NULL,
  `rainfall` double DEFAULT NULL,
  `recorded_at` datetime(6) DEFAULT NULL,
  `temperature` double DEFAULT NULL,
  `wind_speed` double DEFAULT NULL,
  `location_id` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKii4ug1esty7suqfq5b9vxdfno` (`location_id`),
  CONSTRAINT `FKii4ug1esty7suqfq5b9vxdfno` FOREIGN KEY (`location_id`) REFERENCES `geo_location` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `shelter` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `capacity` int NOT NULL,
  `contact_number` varchar(20) NOT NULL,
  `current_occupancy` int NOT NULL,
  `name` varchar(100) NOT NULL,
  `location_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKox38x2owafqb2trdg9v9cmf45` (`location_id`),
  CONSTRAINT `FKox38x2owafqb2trdg9v9cmf45` FOREIGN KEY (`location_id`) REFERENCES `geo_location` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `shelter_resident` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `check_in_time` datetime(6) NOT NULL,
  `name` varchar(100) NOT NULL,
  `shelter_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKar4xxye7o8hnmop48jpst673s` (`shelter_id`),
  CONSTRAINT `FKar4xxye7o8hnmop48jpst673s` FOREIGN KEY (`shelter_id`) REFERENCES `shelter` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `inventory` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `quantity_available` int NOT NULL,
  `resource_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKq4whh9p8wu4vo5a86elifumjp` (`resource_id`),
  CONSTRAINT `FKq4whh9p8wu4vo5a86elifumjp` FOREIGN KEY (`resource_id`) REFERENCES `resource` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `aid_package_item` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `quantity` int NOT NULL,
  `aid_package_id` varchar(255) NOT NULL,
  `resource_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKc3ovxkmuakdao2twtofr9r8qb` (`aid_package_id`),
  KEY `FKjsyofrtoitjkxpgmwt5pnpane` (`resource_id`),
  CONSTRAINT `FKc3ovxkmuakdao2twtofr9r8qb` FOREIGN KEY (`aid_package_id`) REFERENCES `aid_package` (`id`),
  CONSTRAINT `FKjsyofrtoitjkxpgmwt5pnpane` FOREIGN KEY (`resource_id`) REFERENCES `resource` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `aid_distribution` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `package_count` int NOT NULL,
  `aid_package_id` varchar(255) NOT NULL,
  `victim_request_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK7jkxnm0uk9i1pr7d6c72xhfyn` (`aid_package_id`),
  KEY `FK3688mon8qdp9nig6cxqlpprcy` (`victim_request_id`),
  CONSTRAINT `FK3688mon8qdp9nig6cxqlpprcy` FOREIGN KEY (`victim_request_id`) REFERENCES `victim_request` (`id`),
  CONSTRAINT `FK7jkxnm0uk9i1pr7d6c72xhfyn` FOREIGN KEY (`aid_package_id`) REFERENCES `aid_package` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `donation` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `type` enum('GOODS','MONEY') NOT NULL,
  `donor_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK21pq3ymhhlhelfmnqjc51cliy` (`donor_id`),
  CONSTRAINT `FK21pq3ymhhlhelfmnqjc51cliy` FOREIGN KEY (`donor_id`) REFERENCES `donor` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `donation_item` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `quantity` int NOT NULL,
  `donation_id` varchar(255) NOT NULL,
  `resource_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKti4tkiguss34unchrotuobftr` (`donation_id`),
  KEY `FKprbe4am5ncyis2v75gt19s7wg` (`resource_id`),
  CONSTRAINT `FKprbe4am5ncyis2v75gt19s7wg` FOREIGN KEY (`resource_id`) REFERENCES `resource` (`id`),
  CONSTRAINT `FKti4tkiguss34unchrotuobftr` FOREIGN KEY (`donation_id`) REFERENCES `donation` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `donation_payment` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `amount` double NOT NULL,
  `currency` enum('LKR','USD') NOT NULL,
  `payment_method` enum('CARD','CASH') NOT NULL,
  `transaction_reference` varchar(100) NOT NULL,
  `donation_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK6gaei3dkje7bgfi7v3ef3wodw` (`donation_id`),
  CONSTRAINT `FK6gaei3dkje7bgfi7v3ef3wodw` FOREIGN KEY (`donation_id`) REFERENCES `donation` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `rescue_mission` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `notes` text,
  `status` enum('COMPLETED','FAILED','IN_PROGRESS','PENDING') NOT NULL,
  `rescue_team_id` varchar(255) NOT NULL,
  `victim_request_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKctw2o971xamunhm1kaukqfo4s` (`rescue_team_id`),
  KEY `FKdfv8t0uah1nnoioyajew5thtn` (`victim_request_id`),
  CONSTRAINT `FKctw2o971xamunhm1kaukqfo4s` FOREIGN KEY (`rescue_team_id`) REFERENCES `rescue_team` (`id`),
  CONSTRAINT `FKdfv8t0uah1nnoioyajew5thtn` FOREIGN KEY (`victim_request_id`) REFERENCES `victim_request` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE `rescue_update` (
  `id` varchar(255) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `message` text NOT NULL,
  `rescue_mission_id` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKspl07wklqs4i2cmqr3bu1an84` (`rescue_mission_id`),
  CONSTRAINT `FKspl07wklqs4i2cmqr3bu1an84` FOREIGN KEY (`rescue_mission_id`) REFERENCES `rescue_mission` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
