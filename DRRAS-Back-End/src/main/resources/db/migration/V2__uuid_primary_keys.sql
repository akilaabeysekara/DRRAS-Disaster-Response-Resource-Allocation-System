-- V2: replace varchar primary keys and foreign keys with UUID version 4 stored as BINARY(16).
-- Byte order is UUID_TO_BIN(string) with the default swap of 0, which matches Hibernate.
-- MySQL UUID() is version 1 and is not used. V1 is not modified.
-- Existing rows keep their non-key columns. Child foreign keys are rewritten to the parent's new id.
-- Empty tables receive no ids. weather_data.location_id stays nullable.
-- Referential actions stay NO ACTION / NO ACTION. Unique indexes on emails and username are not rebuilt.

CREATE TABLE uuid_pk_map (
    table_name varchar(64) NOT NULL,
    old_id varchar(255) NOT NULL,
    new_id binary(16) NOT NULL,
    PRIMARY KEY (table_name, old_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'geo_location', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `geo_location`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'users', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `users`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'donor', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `donor`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'resource', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `resource`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'aid_package', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `aid_package`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'rescue_team', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `rescue_team`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'disaster_event', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `disaster_event`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'disaster_zone', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `disaster_zone`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'alert', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `alert`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'damage_report', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `damage_report`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'victim_request', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `victim_request`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'weather_data', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `weather_data`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'shelter', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `shelter`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'shelter_resident', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `shelter_resident`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'inventory', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `inventory`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'aid_package_item', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `aid_package_item`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'aid_distribution', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `aid_distribution`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'donation', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `donation`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'donation_item', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `donation_item`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'donation_payment', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `donation_payment`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'rescue_mission', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `rescue_mission`) src;

INSERT INTO uuid_pk_map (table_name, old_id, new_id)
SELECT 'rescue_update', src.id,
UUID_TO_BIN(LOWER(CONCAT(
        SUBSTR(src.h, 1, 8), '-',
        SUBSTR(src.h, 9, 4), '-',
        '4', SUBSTR(src.h, 14, 3), '-',
        LPAD(HEX((CONV(SUBSTR(src.h, 17, 2), 16, 10) & 63) | 128), 2, '0'),
        SUBSTR(src.h, 19, 2), '-',
        SUBSTR(src.h, 21, 12)
    )))
FROM (SELECT id, HEX(RANDOM_BYTES(16)) AS h FROM `rescue_update`) src;

ALTER TABLE `geo_location` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `users` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `donor` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `resource` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `aid_package` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `rescue_team` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `disaster_event` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `disaster_zone` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `alert` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `damage_report` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `victim_request` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `weather_data` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `shelter` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `shelter_resident` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `inventory` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `aid_package_item` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `aid_distribution` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `donation` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `donation_item` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `donation_payment` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `rescue_mission` ADD COLUMN id_bin binary(16) NULL;
ALTER TABLE `rescue_update` ADD COLUMN id_bin binary(16) NULL;

UPDATE `geo_location` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'geo_location' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `users` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'users' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `donor` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'donor' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `resource` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'resource' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `aid_package` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'aid_package' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `rescue_team` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'rescue_team' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `disaster_event` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'disaster_event' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `disaster_zone` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'disaster_zone' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `alert` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'alert' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `damage_report` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'damage_report' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `victim_request` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'victim_request' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `weather_data` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'weather_data' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `shelter` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'shelter' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `shelter_resident` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'shelter_resident' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `inventory` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'inventory' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `aid_package_item` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'aid_package_item' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `aid_distribution` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'aid_distribution' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `donation` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'donation' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `donation_item` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'donation_item' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `donation_payment` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'donation_payment' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `rescue_mission` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'rescue_mission' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

UPDATE `rescue_update` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'rescue_update' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.id
SET row_data.id_bin = mapped.new_id;

ALTER TABLE `disaster_event` ADD COLUMN `location_id_bin` binary(16) NULL;
ALTER TABLE `disaster_zone` ADD COLUMN `disaster_event_id_bin` binary(16) NULL;
ALTER TABLE `disaster_zone` ADD COLUMN `location_id_bin` binary(16) NULL;
ALTER TABLE `alert` ADD COLUMN `disaster_event_id_bin` binary(16) NULL;
ALTER TABLE `damage_report` ADD COLUMN `disaster_event_id_bin` binary(16) NULL;
ALTER TABLE `victim_request` ADD COLUMN `disaster_event_id_bin` binary(16) NULL;
ALTER TABLE `victim_request` ADD COLUMN `location_id_bin` binary(16) NULL;
ALTER TABLE `weather_data` ADD COLUMN `location_id_bin` binary(16) NULL;
ALTER TABLE `shelter` ADD COLUMN `location_id_bin` binary(16) NULL;
ALTER TABLE `shelter_resident` ADD COLUMN `shelter_id_bin` binary(16) NULL;
ALTER TABLE `inventory` ADD COLUMN `resource_id_bin` binary(16) NULL;
ALTER TABLE `aid_package_item` ADD COLUMN `aid_package_id_bin` binary(16) NULL;
ALTER TABLE `aid_package_item` ADD COLUMN `resource_id_bin` binary(16) NULL;
ALTER TABLE `aid_distribution` ADD COLUMN `victim_request_id_bin` binary(16) NULL;
ALTER TABLE `aid_distribution` ADD COLUMN `aid_package_id_bin` binary(16) NULL;
ALTER TABLE `donation` ADD COLUMN `donor_id_bin` binary(16) NULL;
ALTER TABLE `donation_item` ADD COLUMN `donation_id_bin` binary(16) NULL;
ALTER TABLE `donation_item` ADD COLUMN `resource_id_bin` binary(16) NULL;
ALTER TABLE `donation_payment` ADD COLUMN `donation_id_bin` binary(16) NULL;
ALTER TABLE `rescue_mission` ADD COLUMN `rescue_team_id_bin` binary(16) NULL;
ALTER TABLE `rescue_mission` ADD COLUMN `victim_request_id_bin` binary(16) NULL;
ALTER TABLE `rescue_update` ADD COLUMN `rescue_mission_id_bin` binary(16) NULL;

UPDATE `disaster_event` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'geo_location' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`location_id`
SET row_data.`location_id_bin` = mapped.new_id;

UPDATE `disaster_zone` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'disaster_event' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`disaster_event_id`
SET row_data.`disaster_event_id_bin` = mapped.new_id;

UPDATE `disaster_zone` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'geo_location' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`location_id`
SET row_data.`location_id_bin` = mapped.new_id;

UPDATE `alert` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'disaster_event' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`disaster_event_id`
SET row_data.`disaster_event_id_bin` = mapped.new_id;

UPDATE `damage_report` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'disaster_event' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`disaster_event_id`
SET row_data.`disaster_event_id_bin` = mapped.new_id;

UPDATE `victim_request` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'disaster_event' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`disaster_event_id`
SET row_data.`disaster_event_id_bin` = mapped.new_id;

UPDATE `victim_request` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'geo_location' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`location_id`
SET row_data.`location_id_bin` = mapped.new_id;

UPDATE `weather_data` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'geo_location' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`location_id`
SET row_data.`location_id_bin` = mapped.new_id;

UPDATE `shelter` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'geo_location' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`location_id`
SET row_data.`location_id_bin` = mapped.new_id;

UPDATE `shelter_resident` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'shelter' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`shelter_id`
SET row_data.`shelter_id_bin` = mapped.new_id;

UPDATE `inventory` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'resource' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`resource_id`
SET row_data.`resource_id_bin` = mapped.new_id;

UPDATE `aid_package_item` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'aid_package' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`aid_package_id`
SET row_data.`aid_package_id_bin` = mapped.new_id;

UPDATE `aid_package_item` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'resource' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`resource_id`
SET row_data.`resource_id_bin` = mapped.new_id;

UPDATE `aid_distribution` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'victim_request' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`victim_request_id`
SET row_data.`victim_request_id_bin` = mapped.new_id;

UPDATE `aid_distribution` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'aid_package' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`aid_package_id`
SET row_data.`aid_package_id_bin` = mapped.new_id;

UPDATE `donation` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'donor' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`donor_id`
SET row_data.`donor_id_bin` = mapped.new_id;

UPDATE `donation_item` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'donation' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`donation_id`
SET row_data.`donation_id_bin` = mapped.new_id;

UPDATE `donation_item` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'resource' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`resource_id`
SET row_data.`resource_id_bin` = mapped.new_id;

UPDATE `donation_payment` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'donation' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`donation_id`
SET row_data.`donation_id_bin` = mapped.new_id;

UPDATE `rescue_mission` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'rescue_team' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`rescue_team_id`
SET row_data.`rescue_team_id_bin` = mapped.new_id;

UPDATE `rescue_mission` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'victim_request' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`victim_request_id`
SET row_data.`victim_request_id_bin` = mapped.new_id;

UPDATE `rescue_update` row_data
JOIN uuid_pk_map mapped
    ON mapped.table_name COLLATE utf8mb4_unicode_ci = 'rescue_mission' COLLATE utf8mb4_unicode_ci AND mapped.old_id = row_data.`rescue_mission_id`
SET row_data.`rescue_mission_id_bin` = mapped.new_id;

ALTER TABLE `disaster_event` DROP FOREIGN KEY `FKc2oykiflv6spcdje7ajybcyd9`;
ALTER TABLE `disaster_zone` DROP FOREIGN KEY `FKl78amtl7fcfykqiddj4qko3xs`;
ALTER TABLE `disaster_zone` DROP FOREIGN KEY `FKn7wdd97nlsrrxkpl9b4jsw57b`;
ALTER TABLE `alert` DROP FOREIGN KEY `FKjv4y48rybhds6d1m1ncckmoic`;
ALTER TABLE `damage_report` DROP FOREIGN KEY `FK4tnpc42daq82voj6l5eg9a65b`;
ALTER TABLE `victim_request` DROP FOREIGN KEY `FKbur707obgyeh2wxdpsxnt83h7`;
ALTER TABLE `victim_request` DROP FOREIGN KEY `FKckun92bg65sep3ettl01ogi0a`;
ALTER TABLE `weather_data` DROP FOREIGN KEY `FKii4ug1esty7suqfq5b9vxdfno`;
ALTER TABLE `shelter` DROP FOREIGN KEY `FKox38x2owafqb2trdg9v9cmf45`;
ALTER TABLE `shelter_resident` DROP FOREIGN KEY `FKar4xxye7o8hnmop48jpst673s`;
ALTER TABLE `inventory` DROP FOREIGN KEY `FKq4whh9p8wu4vo5a86elifumjp`;
ALTER TABLE `aid_package_item` DROP FOREIGN KEY `FKc3ovxkmuakdao2twtofr9r8qb`;
ALTER TABLE `aid_package_item` DROP FOREIGN KEY `FKjsyofrtoitjkxpgmwt5pnpane`;
ALTER TABLE `aid_distribution` DROP FOREIGN KEY `FK3688mon8qdp9nig6cxqlpprcy`;
ALTER TABLE `aid_distribution` DROP FOREIGN KEY `FK7jkxnm0uk9i1pr7d6c72xhfyn`;
ALTER TABLE `donation` DROP FOREIGN KEY `FK21pq3ymhhlhelfmnqjc51cliy`;
ALTER TABLE `donation_item` DROP FOREIGN KEY `FKti4tkiguss34unchrotuobftr`;
ALTER TABLE `donation_item` DROP FOREIGN KEY `FKprbe4am5ncyis2v75gt19s7wg`;
ALTER TABLE `donation_payment` DROP FOREIGN KEY `FK6gaei3dkje7bgfi7v3ef3wodw`;
ALTER TABLE `rescue_mission` DROP FOREIGN KEY `FKctw2o971xamunhm1kaukqfo4s`;
ALTER TABLE `rescue_mission` DROP FOREIGN KEY `FKdfv8t0uah1nnoioyajew5thtn`;
ALTER TABLE `rescue_update` DROP FOREIGN KEY `FKspl07wklqs4i2cmqr3bu1an84`;

ALTER TABLE `geo_location` DROP PRIMARY KEY;
ALTER TABLE `geo_location` DROP COLUMN id;
ALTER TABLE `geo_location` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `geo_location` ADD PRIMARY KEY (id);

ALTER TABLE `users` DROP PRIMARY KEY;
ALTER TABLE `users` DROP COLUMN id;
ALTER TABLE `users` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `users` ADD PRIMARY KEY (id);

ALTER TABLE `donor` DROP PRIMARY KEY;
ALTER TABLE `donor` DROP COLUMN id;
ALTER TABLE `donor` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `donor` ADD PRIMARY KEY (id);

ALTER TABLE `resource` DROP PRIMARY KEY;
ALTER TABLE `resource` DROP COLUMN id;
ALTER TABLE `resource` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `resource` ADD PRIMARY KEY (id);

ALTER TABLE `aid_package` DROP PRIMARY KEY;
ALTER TABLE `aid_package` DROP COLUMN id;
ALTER TABLE `aid_package` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `aid_package` ADD PRIMARY KEY (id);

ALTER TABLE `rescue_team` DROP PRIMARY KEY;
ALTER TABLE `rescue_team` DROP COLUMN id;
ALTER TABLE `rescue_team` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `rescue_team` ADD PRIMARY KEY (id);

ALTER TABLE `disaster_event` DROP PRIMARY KEY;
ALTER TABLE `disaster_event` DROP COLUMN id;
ALTER TABLE `disaster_event` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `disaster_event` ADD PRIMARY KEY (id);

ALTER TABLE `disaster_zone` DROP PRIMARY KEY;
ALTER TABLE `disaster_zone` DROP COLUMN id;
ALTER TABLE `disaster_zone` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `disaster_zone` ADD PRIMARY KEY (id);

ALTER TABLE `alert` DROP PRIMARY KEY;
ALTER TABLE `alert` DROP COLUMN id;
ALTER TABLE `alert` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `alert` ADD PRIMARY KEY (id);

ALTER TABLE `damage_report` DROP PRIMARY KEY;
ALTER TABLE `damage_report` DROP COLUMN id;
ALTER TABLE `damage_report` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `damage_report` ADD PRIMARY KEY (id);

ALTER TABLE `victim_request` DROP PRIMARY KEY;
ALTER TABLE `victim_request` DROP COLUMN id;
ALTER TABLE `victim_request` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `victim_request` ADD PRIMARY KEY (id);

ALTER TABLE `weather_data` DROP PRIMARY KEY;
ALTER TABLE `weather_data` DROP COLUMN id;
ALTER TABLE `weather_data` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `weather_data` ADD PRIMARY KEY (id);

ALTER TABLE `shelter` DROP PRIMARY KEY;
ALTER TABLE `shelter` DROP COLUMN id;
ALTER TABLE `shelter` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `shelter` ADD PRIMARY KEY (id);

ALTER TABLE `shelter_resident` DROP PRIMARY KEY;
ALTER TABLE `shelter_resident` DROP COLUMN id;
ALTER TABLE `shelter_resident` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `shelter_resident` ADD PRIMARY KEY (id);

ALTER TABLE `inventory` DROP PRIMARY KEY;
ALTER TABLE `inventory` DROP COLUMN id;
ALTER TABLE `inventory` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `inventory` ADD PRIMARY KEY (id);

ALTER TABLE `aid_package_item` DROP PRIMARY KEY;
ALTER TABLE `aid_package_item` DROP COLUMN id;
ALTER TABLE `aid_package_item` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `aid_package_item` ADD PRIMARY KEY (id);

ALTER TABLE `aid_distribution` DROP PRIMARY KEY;
ALTER TABLE `aid_distribution` DROP COLUMN id;
ALTER TABLE `aid_distribution` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `aid_distribution` ADD PRIMARY KEY (id);

ALTER TABLE `donation` DROP PRIMARY KEY;
ALTER TABLE `donation` DROP COLUMN id;
ALTER TABLE `donation` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `donation` ADD PRIMARY KEY (id);

ALTER TABLE `donation_item` DROP PRIMARY KEY;
ALTER TABLE `donation_item` DROP COLUMN id;
ALTER TABLE `donation_item` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `donation_item` ADD PRIMARY KEY (id);

ALTER TABLE `donation_payment` DROP PRIMARY KEY;
ALTER TABLE `donation_payment` DROP COLUMN id;
ALTER TABLE `donation_payment` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `donation_payment` ADD PRIMARY KEY (id);

ALTER TABLE `rescue_mission` DROP PRIMARY KEY;
ALTER TABLE `rescue_mission` DROP COLUMN id;
ALTER TABLE `rescue_mission` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `rescue_mission` ADD PRIMARY KEY (id);

ALTER TABLE `rescue_update` DROP PRIMARY KEY;
ALTER TABLE `rescue_update` DROP COLUMN id;
ALTER TABLE `rescue_update` CHANGE COLUMN id_bin id binary(16) NOT NULL;
ALTER TABLE `rescue_update` ADD PRIMARY KEY (id);

ALTER TABLE `disaster_event` DROP COLUMN `location_id`;
ALTER TABLE `disaster_event` CHANGE COLUMN `location_id_bin` `location_id` binary(16) NOT NULL;

ALTER TABLE `disaster_zone` DROP COLUMN `disaster_event_id`;
ALTER TABLE `disaster_zone` CHANGE COLUMN `disaster_event_id_bin` `disaster_event_id` binary(16) NOT NULL;

ALTER TABLE `disaster_zone` DROP COLUMN `location_id`;
ALTER TABLE `disaster_zone` CHANGE COLUMN `location_id_bin` `location_id` binary(16) NOT NULL;

ALTER TABLE `alert` DROP COLUMN `disaster_event_id`;
ALTER TABLE `alert` CHANGE COLUMN `disaster_event_id_bin` `disaster_event_id` binary(16) NOT NULL;

ALTER TABLE `damage_report` DROP COLUMN `disaster_event_id`;
ALTER TABLE `damage_report` CHANGE COLUMN `disaster_event_id_bin` `disaster_event_id` binary(16) NOT NULL;

ALTER TABLE `victim_request` DROP COLUMN `disaster_event_id`;
ALTER TABLE `victim_request` CHANGE COLUMN `disaster_event_id_bin` `disaster_event_id` binary(16) NOT NULL;

ALTER TABLE `victim_request` DROP COLUMN `location_id`;
ALTER TABLE `victim_request` CHANGE COLUMN `location_id_bin` `location_id` binary(16) NOT NULL;

ALTER TABLE `weather_data` DROP COLUMN `location_id`;
ALTER TABLE `weather_data` CHANGE COLUMN `location_id_bin` `location_id` binary(16) NULL;

ALTER TABLE `shelter` DROP COLUMN `location_id`;
ALTER TABLE `shelter` CHANGE COLUMN `location_id_bin` `location_id` binary(16) NOT NULL;

ALTER TABLE `shelter_resident` DROP COLUMN `shelter_id`;
ALTER TABLE `shelter_resident` CHANGE COLUMN `shelter_id_bin` `shelter_id` binary(16) NOT NULL;

ALTER TABLE `inventory` DROP COLUMN `resource_id`;
ALTER TABLE `inventory` CHANGE COLUMN `resource_id_bin` `resource_id` binary(16) NOT NULL;

ALTER TABLE `aid_package_item` DROP COLUMN `aid_package_id`;
ALTER TABLE `aid_package_item` CHANGE COLUMN `aid_package_id_bin` `aid_package_id` binary(16) NOT NULL;

ALTER TABLE `aid_package_item` DROP COLUMN `resource_id`;
ALTER TABLE `aid_package_item` CHANGE COLUMN `resource_id_bin` `resource_id` binary(16) NOT NULL;

ALTER TABLE `aid_distribution` DROP COLUMN `victim_request_id`;
ALTER TABLE `aid_distribution` CHANGE COLUMN `victim_request_id_bin` `victim_request_id` binary(16) NOT NULL;

ALTER TABLE `aid_distribution` DROP COLUMN `aid_package_id`;
ALTER TABLE `aid_distribution` CHANGE COLUMN `aid_package_id_bin` `aid_package_id` binary(16) NOT NULL;

ALTER TABLE `donation` DROP COLUMN `donor_id`;
ALTER TABLE `donation` CHANGE COLUMN `donor_id_bin` `donor_id` binary(16) NOT NULL;

ALTER TABLE `donation_item` DROP COLUMN `donation_id`;
ALTER TABLE `donation_item` CHANGE COLUMN `donation_id_bin` `donation_id` binary(16) NOT NULL;

ALTER TABLE `donation_item` DROP COLUMN `resource_id`;
ALTER TABLE `donation_item` CHANGE COLUMN `resource_id_bin` `resource_id` binary(16) NOT NULL;

ALTER TABLE `donation_payment` DROP COLUMN `donation_id`;
ALTER TABLE `donation_payment` CHANGE COLUMN `donation_id_bin` `donation_id` binary(16) NOT NULL;

ALTER TABLE `rescue_mission` DROP COLUMN `rescue_team_id`;
ALTER TABLE `rescue_mission` CHANGE COLUMN `rescue_team_id_bin` `rescue_team_id` binary(16) NOT NULL;

ALTER TABLE `rescue_mission` DROP COLUMN `victim_request_id`;
ALTER TABLE `rescue_mission` CHANGE COLUMN `victim_request_id_bin` `victim_request_id` binary(16) NOT NULL;

ALTER TABLE `rescue_update` DROP COLUMN `rescue_mission_id`;
ALTER TABLE `rescue_update` CHANGE COLUMN `rescue_mission_id_bin` `rescue_mission_id` binary(16) NOT NULL;

ALTER TABLE `disaster_event`
    ADD KEY `FKc2oykiflv6spcdje7ajybcyd9` (`location_id`),
    ADD CONSTRAINT `FKc2oykiflv6spcdje7ajybcyd9` FOREIGN KEY (`location_id`) REFERENCES `geo_location` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `disaster_zone`
    ADD KEY `FKl78amtl7fcfykqiddj4qko3xs` (`disaster_event_id`),
    ADD CONSTRAINT `FKl78amtl7fcfykqiddj4qko3xs` FOREIGN KEY (`disaster_event_id`) REFERENCES `disaster_event` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `disaster_zone`
    ADD KEY `FKn7wdd97nlsrrxkpl9b4jsw57b` (`location_id`),
    ADD CONSTRAINT `FKn7wdd97nlsrrxkpl9b4jsw57b` FOREIGN KEY (`location_id`) REFERENCES `geo_location` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `alert`
    ADD KEY `FKjv4y48rybhds6d1m1ncckmoic` (`disaster_event_id`),
    ADD CONSTRAINT `FKjv4y48rybhds6d1m1ncckmoic` FOREIGN KEY (`disaster_event_id`) REFERENCES `disaster_event` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `damage_report`
    ADD KEY `FK4tnpc42daq82voj6l5eg9a65b` (`disaster_event_id`),
    ADD CONSTRAINT `FK4tnpc42daq82voj6l5eg9a65b` FOREIGN KEY (`disaster_event_id`) REFERENCES `disaster_event` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `victim_request`
    ADD KEY `FKbur707obgyeh2wxdpsxnt83h7` (`disaster_event_id`),
    ADD CONSTRAINT `FKbur707obgyeh2wxdpsxnt83h7` FOREIGN KEY (`disaster_event_id`) REFERENCES `disaster_event` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `victim_request`
    ADD KEY `FKckun92bg65sep3ettl01ogi0a` (`location_id`),
    ADD CONSTRAINT `FKckun92bg65sep3ettl01ogi0a` FOREIGN KEY (`location_id`) REFERENCES `geo_location` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `weather_data`
    ADD KEY `FKii4ug1esty7suqfq5b9vxdfno` (`location_id`),
    ADD CONSTRAINT `FKii4ug1esty7suqfq5b9vxdfno` FOREIGN KEY (`location_id`) REFERENCES `geo_location` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `shelter`
    ADD KEY `FKox38x2owafqb2trdg9v9cmf45` (`location_id`),
    ADD CONSTRAINT `FKox38x2owafqb2trdg9v9cmf45` FOREIGN KEY (`location_id`) REFERENCES `geo_location` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `shelter_resident`
    ADD KEY `FKar4xxye7o8hnmop48jpst673s` (`shelter_id`),
    ADD CONSTRAINT `FKar4xxye7o8hnmop48jpst673s` FOREIGN KEY (`shelter_id`) REFERENCES `shelter` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `inventory`
    ADD KEY `FKq4whh9p8wu4vo5a86elifumjp` (`resource_id`),
    ADD CONSTRAINT `FKq4whh9p8wu4vo5a86elifumjp` FOREIGN KEY (`resource_id`) REFERENCES `resource` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `aid_package_item`
    ADD KEY `FKc3ovxkmuakdao2twtofr9r8qb` (`aid_package_id`),
    ADD CONSTRAINT `FKc3ovxkmuakdao2twtofr9r8qb` FOREIGN KEY (`aid_package_id`) REFERENCES `aid_package` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `aid_package_item`
    ADD KEY `FKjsyofrtoitjkxpgmwt5pnpane` (`resource_id`),
    ADD CONSTRAINT `FKjsyofrtoitjkxpgmwt5pnpane` FOREIGN KEY (`resource_id`) REFERENCES `resource` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `aid_distribution`
    ADD KEY `FK3688mon8qdp9nig6cxqlpprcy` (`victim_request_id`),
    ADD CONSTRAINT `FK3688mon8qdp9nig6cxqlpprcy` FOREIGN KEY (`victim_request_id`) REFERENCES `victim_request` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `aid_distribution`
    ADD KEY `FK7jkxnm0uk9i1pr7d6c72xhfyn` (`aid_package_id`),
    ADD CONSTRAINT `FK7jkxnm0uk9i1pr7d6c72xhfyn` FOREIGN KEY (`aid_package_id`) REFERENCES `aid_package` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `donation`
    ADD KEY `FK21pq3ymhhlhelfmnqjc51cliy` (`donor_id`),
    ADD CONSTRAINT `FK21pq3ymhhlhelfmnqjc51cliy` FOREIGN KEY (`donor_id`) REFERENCES `donor` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `donation_item`
    ADD KEY `FKti4tkiguss34unchrotuobftr` (`donation_id`),
    ADD CONSTRAINT `FKti4tkiguss34unchrotuobftr` FOREIGN KEY (`donation_id`) REFERENCES `donation` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `donation_item`
    ADD KEY `FKprbe4am5ncyis2v75gt19s7wg` (`resource_id`),
    ADD CONSTRAINT `FKprbe4am5ncyis2v75gt19s7wg` FOREIGN KEY (`resource_id`) REFERENCES `resource` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `donation_payment`
    ADD KEY `FK6gaei3dkje7bgfi7v3ef3wodw` (`donation_id`),
    ADD CONSTRAINT `FK6gaei3dkje7bgfi7v3ef3wodw` FOREIGN KEY (`donation_id`) REFERENCES `donation` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `rescue_mission`
    ADD KEY `FKctw2o971xamunhm1kaukqfo4s` (`rescue_team_id`),
    ADD CONSTRAINT `FKctw2o971xamunhm1kaukqfo4s` FOREIGN KEY (`rescue_team_id`) REFERENCES `rescue_team` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `rescue_mission`
    ADD KEY `FKdfv8t0uah1nnoioyajew5thtn` (`victim_request_id`),
    ADD CONSTRAINT `FKdfv8t0uah1nnoioyajew5thtn` FOREIGN KEY (`victim_request_id`) REFERENCES `victim_request` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

ALTER TABLE `rescue_update`
    ADD KEY `FKspl07wklqs4i2cmqr3bu1an84` (`rescue_mission_id`),
    ADD CONSTRAINT `FKspl07wklqs4i2cmqr3bu1an84` FOREIGN KEY (`rescue_mission_id`) REFERENCES `rescue_mission` (id)
    ON DELETE NO ACTION ON UPDATE NO ACTION;

DROP TABLE uuid_pk_map;
