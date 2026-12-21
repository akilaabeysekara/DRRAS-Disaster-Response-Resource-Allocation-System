-- Renew every application table except users with 6 demonstration rows.
-- flyway_schema_history is not touched.
-- Existing user accounts, including the production administrator, stay in place.
-- Disaster types never include TSUNAMI.
-- Each disaster, zone, and shelter uses its own nearby geo_location.
-- Safe to run again: it clears non-user application rows, then inserts the 6-row set.

SET NAMES utf8mb4;
START TRANSACTION;
SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM aid_distribution_reservation;
DELETE FROM rescue_mission_reservation;
DELETE FROM distribution_line;
DELETE FROM distribution_event;
DELETE FROM aid_distribution;
DELETE FROM team_package_assignment;
DELETE FROM rescue_update;
DELETE FROM rescue_mission;
DELETE FROM donation_item;
DELETE FROM donation_payment;
DELETE FROM donation_event;
DELETE FROM donation;
DELETE FROM aid_package_item;
DELETE FROM resource_movement;
DELETE FROM resource_reservation;
DELETE FROM shelter_resident_event;
DELETE FROM shelter_resident;
DELETE FROM shelter_event;
DELETE FROM victim_request_event;
DELETE FROM request_person;
DELETE FROM household_member;
DELETE FROM verification_event;
DELETE FROM residency_event;
DELETE FROM disaster_residency;
DELETE FROM zone_risk_event;
DELETE FROM geo_location_event;
DELETE FROM alert;
DELETE FROM damage_report;
DELETE FROM disaster_event_history;
DELETE FROM weather_data;
DELETE FROM disaster_zone;
DELETE FROM inventory;
DELETE FROM shelter;
DELETE FROM victim_request;
DELETE FROM rescue_team;
DELETE FROM aid_package;
DELETE FROM donor;
DELETE FROM household;
DELETE FROM person;
DELETE FROM resource;
DELETE FROM disaster_event;
DELETE FROM password_reset_token;
DELETE FROM geo_location;

SET FOREIGN_KEY_CHECKS = 1;

SET @actor = (
    SELECT id FROM users
    WHERE role IN ('OFFICER', 'ADMIN')
    ORDER BY CASE role WHEN 'OFFICER' THEN 0 ELSE 1 END, username
    LIMIT 1
);
SET @toku1 = (SELECT id FROM users ORDER BY username LIMIT 1 OFFSET 0);
SET @toku2 = (SELECT id FROM users ORDER BY username LIMIT 1 OFFSET 1);
SET @toku3 = (SELECT id FROM users ORDER BY username LIMIT 1 OFFSET 2);
SET @toku4 = (SELECT id FROM users ORDER BY username LIMIT 1 OFFSET 3);
SET @toku5 = (SELECT id FROM users ORDER BY username LIMIT 1 OFFSET 4);
SET @toku6 = (SELECT id FROM users ORDER BY username LIMIT 1 OFFSET 5);

-- Disaster sites
SET @gd1 = UNHEX('b22ce001000140008000000000000001');
SET @gd2 = UNHEX('b22ce001000140008000000000000002');
SET @gd3 = UNHEX('b22ce001000140008000000000000003');
SET @gd4 = UNHEX('b22ce001000140008000000000000004');
SET @gd5 = UNHEX('b22ce001000140008000000000000005');
SET @gd6 = UNHEX('b22ce001000140008000000000000006');
-- Nearby zone sites
SET @gz1 = UNHEX('b22ce001000140008000000000000011');
SET @gz2 = UNHEX('b22ce001000140008000000000000012');
SET @gz3 = UNHEX('b22ce001000140008000000000000013');
SET @gz4 = UNHEX('b22ce001000140008000000000000014');
SET @gz5 = UNHEX('b22ce001000140008000000000000015');
SET @gz6 = UNHEX('b22ce001000140008000000000000016');
-- Nearby shelter sites
SET @gs1 = UNHEX('b22ce001000140008000000000000021');
SET @gs2 = UNHEX('b22ce001000140008000000000000022');
SET @gs3 = UNHEX('b22ce001000140008000000000000023');
SET @gs4 = UNHEX('b22ce001000140008000000000000024');
SET @gs5 = UNHEX('b22ce001000140008000000000000025');
SET @gs6 = UNHEX('b22ce001000140008000000000000026');

SET @d1 = UNHEX('b22ce003000140008000000000000001');
SET @d2 = UNHEX('b22ce003000140008000000000000002');
SET @d3 = UNHEX('b22ce003000140008000000000000003');
SET @d4 = UNHEX('b22ce003000140008000000000000004');
SET @d5 = UNHEX('b22ce003000140008000000000000005');
SET @d6 = UNHEX('b22ce003000140008000000000000006');
SET @p1 = UNHEX('b22ce004000140008000000000000001');
SET @p2 = UNHEX('b22ce004000140008000000000000002');
SET @p3 = UNHEX('b22ce004000140008000000000000003');
SET @p4 = UNHEX('b22ce004000140008000000000000004');
SET @p5 = UNHEX('b22ce004000140008000000000000005');
SET @p6 = UNHEX('b22ce004000140008000000000000006');
SET @h1 = UNHEX('b22ce005000140008000000000000001');
SET @h2 = UNHEX('b22ce005000140008000000000000002');
SET @h3 = UNHEX('b22ce005000140008000000000000003');
SET @h4 = UNHEX('b22ce005000140008000000000000004');
SET @h5 = UNHEX('b22ce005000140008000000000000005');
SET @h6 = UNHEX('b22ce005000140008000000000000006');
SET @r1 = UNHEX('b22ce006000140008000000000000001');
SET @r2 = UNHEX('b22ce006000140008000000000000002');
SET @r3 = UNHEX('b22ce006000140008000000000000003');
SET @r4 = UNHEX('b22ce006000140008000000000000004');
SET @r5 = UNHEX('b22ce006000140008000000000000005');
SET @r6 = UNHEX('b22ce006000140008000000000000006');
SET @i1 = UNHEX('b22ce007000140008000000000000001');
SET @i2 = UNHEX('b22ce007000140008000000000000002');
SET @i3 = UNHEX('b22ce007000140008000000000000003');
SET @i4 = UNHEX('b22ce007000140008000000000000004');
SET @i5 = UNHEX('b22ce007000140008000000000000005');
SET @i6 = UNHEX('b22ce007000140008000000000000006');
SET @v1 = UNHEX('b22ce008000140008000000000000001');
SET @v2 = UNHEX('b22ce008000140008000000000000002');
SET @v3 = UNHEX('b22ce008000140008000000000000003');
SET @v4 = UNHEX('b22ce008000140008000000000000004');
SET @v5 = UNHEX('b22ce008000140008000000000000005');
SET @v6 = UNHEX('b22ce008000140008000000000000006');
SET @t1 = UNHEX('b22ce009000140008000000000000001');
SET @t2 = UNHEX('b22ce009000140008000000000000002');
SET @t3 = UNHEX('b22ce009000140008000000000000003');
SET @t4 = UNHEX('b22ce009000140008000000000000004');
SET @t5 = UNHEX('b22ce009000140008000000000000005');
SET @t6 = UNHEX('b22ce009000140008000000000000006');
SET @m1 = UNHEX('b22ce00a000140008000000000000001');
SET @m2 = UNHEX('b22ce00a000140008000000000000002');
SET @m3 = UNHEX('b22ce00a000140008000000000000003');
SET @m4 = UNHEX('b22ce00a000140008000000000000004');
SET @m5 = UNHEX('b22ce00a000140008000000000000005');
SET @m6 = UNHEX('b22ce00a000140008000000000000006');
SET @k1 = UNHEX('b22ce00b000140008000000000000001');
SET @k2 = UNHEX('b22ce00b000140008000000000000002');
SET @k3 = UNHEX('b22ce00b000140008000000000000003');
SET @k4 = UNHEX('b22ce00b000140008000000000000004');
SET @k5 = UNHEX('b22ce00b000140008000000000000005');
SET @k6 = UNHEX('b22ce00b000140008000000000000006');
SET @n1 = UNHEX('b22ce00c000140008000000000000001');
SET @n2 = UNHEX('b22ce00c000140008000000000000002');
SET @n3 = UNHEX('b22ce00c000140008000000000000003');
SET @n4 = UNHEX('b22ce00c000140008000000000000004');
SET @n5 = UNHEX('b22ce00c000140008000000000000005');
SET @n6 = UNHEX('b22ce00c000140008000000000000006');
SET @o1 = UNHEX('b22ce00d000140008000000000000001');
SET @o2 = UNHEX('b22ce00d000140008000000000000002');
SET @o3 = UNHEX('b22ce00d000140008000000000000003');
SET @o4 = UNHEX('b22ce00d000140008000000000000004');
SET @o5 = UNHEX('b22ce00d000140008000000000000005');
SET @o6 = UNHEX('b22ce00d000140008000000000000006');
SET @s1 = UNHEX('b22ce00e000140008000000000000001');
SET @s2 = UNHEX('b22ce00e000140008000000000000002');
SET @s3 = UNHEX('b22ce00e000140008000000000000003');
SET @s4 = UNHEX('b22ce00e000140008000000000000004');
SET @s5 = UNHEX('b22ce00e000140008000000000000005');
SET @s6 = UNHEX('b22ce00e000140008000000000000006');
SET @z1 = UNHEX('b22ce00f000140008000000000000001');
SET @z2 = UNHEX('b22ce00f000140008000000000000002');
SET @z3 = UNHEX('b22ce00f000140008000000000000003');
SET @z4 = UNHEX('b22ce00f000140008000000000000004');
SET @z5 = UNHEX('b22ce00f000140008000000000000005');
SET @z6 = UNHEX('b22ce00f000140008000000000000006');
SET @rv1 = UNHEX('b22ce010000140008000000000000001');
SET @rv2 = UNHEX('b22ce010000140008000000000000002');
SET @rv3 = UNHEX('b22ce010000140008000000000000003');
SET @rv4 = UNHEX('b22ce010000140008000000000000004');
SET @rv5 = UNHEX('b22ce010000140008000000000000005');
SET @rv6 = UNHEX('b22ce010000140008000000000000006');
SET @mv1 = UNHEX('b22ce011000140008000000000000001');
SET @mv2 = UNHEX('b22ce011000140008000000000000002');
SET @mv3 = UNHEX('b22ce011000140008000000000000003');
SET @mv4 = UNHEX('b22ce011000140008000000000000004');
SET @mv5 = UNHEX('b22ce011000140008000000000000005');
SET @mv6 = UNHEX('b22ce011000140008000000000000006');
SET @pi1 = UNHEX('b22ce012000140008000000000000001');
SET @pi2 = UNHEX('b22ce012000140008000000000000002');
SET @pi3 = UNHEX('b22ce012000140008000000000000003');
SET @pi4 = UNHEX('b22ce012000140008000000000000004');
SET @pi5 = UNHEX('b22ce012000140008000000000000005');
SET @pi6 = UNHEX('b22ce012000140008000000000000006');
SET @ad1 = UNHEX('b22ce013000140008000000000000001');
SET @ad2 = UNHEX('b22ce013000140008000000000000002');
SET @ad3 = UNHEX('b22ce013000140008000000000000003');
SET @ad4 = UNHEX('b22ce013000140008000000000000004');
SET @ad5 = UNHEX('b22ce013000140008000000000000005');
SET @ad6 = UNHEX('b22ce013000140008000000000000006');
SET @de1 = UNHEX('b22ce014000140008000000000000001');
SET @de2 = UNHEX('b22ce014000140008000000000000002');
SET @de3 = UNHEX('b22ce014000140008000000000000003');
SET @de4 = UNHEX('b22ce014000140008000000000000004');
SET @de5 = UNHEX('b22ce014000140008000000000000005');
SET @de6 = UNHEX('b22ce014000140008000000000000006');
SET @dl1 = UNHEX('b22ce015000140008000000000000001');
SET @dl2 = UNHEX('b22ce015000140008000000000000002');
SET @dl3 = UNHEX('b22ce015000140008000000000000003');
SET @dl4 = UNHEX('b22ce015000140008000000000000004');
SET @dl5 = UNHEX('b22ce015000140008000000000000005');
SET @dl6 = UNHEX('b22ce015000140008000000000000006');
SET @oe1 = UNHEX('b22ce016000140008000000000000001');
SET @oe2 = UNHEX('b22ce016000140008000000000000002');
SET @oe3 = UNHEX('b22ce016000140008000000000000003');
SET @oe4 = UNHEX('b22ce016000140008000000000000004');
SET @oe5 = UNHEX('b22ce016000140008000000000000005');
SET @oe6 = UNHEX('b22ce016000140008000000000000006');
SET @oi1 = UNHEX('b22ce017000140008000000000000001');
SET @oi2 = UNHEX('b22ce017000140008000000000000002');
SET @oi3 = UNHEX('b22ce017000140008000000000000003');
SET @oi4 = UNHEX('b22ce017000140008000000000000004');
SET @oi5 = UNHEX('b22ce017000140008000000000000005');
SET @oi6 = UNHEX('b22ce017000140008000000000000006');
SET @op1 = UNHEX('b22ce018000140008000000000000001');
SET @op2 = UNHEX('b22ce018000140008000000000000002');
SET @op3 = UNHEX('b22ce018000140008000000000000003');
SET @op4 = UNHEX('b22ce018000140008000000000000004');
SET @op5 = UNHEX('b22ce018000140008000000000000005');
SET @op6 = UNHEX('b22ce018000140008000000000000006');
SET @a1 = UNHEX('b22ce019000140008000000000000001');
SET @a2 = UNHEX('b22ce019000140008000000000000002');
SET @a3 = UNHEX('b22ce019000140008000000000000003');
SET @a4 = UNHEX('b22ce019000140008000000000000004');
SET @a5 = UNHEX('b22ce019000140008000000000000005');
SET @a6 = UNHEX('b22ce019000140008000000000000006');
SET @dm1 = UNHEX('b22ce01a000140008000000000000001');
SET @dm2 = UNHEX('b22ce01a000140008000000000000002');
SET @dm3 = UNHEX('b22ce01a000140008000000000000003');
SET @dm4 = UNHEX('b22ce01a000140008000000000000004');
SET @dm5 = UNHEX('b22ce01a000140008000000000000005');
SET @dm6 = UNHEX('b22ce01a000140008000000000000006');
SET @dh1 = UNHEX('b22ce01b000140008000000000000001');
SET @dh2 = UNHEX('b22ce01b000140008000000000000002');
SET @dh3 = UNHEX('b22ce01b000140008000000000000003');
SET @dh4 = UNHEX('b22ce01b000140008000000000000004');
SET @dh5 = UNHEX('b22ce01b000140008000000000000005');
SET @dh6 = UNHEX('b22ce01b000140008000000000000006');
SET @dr1 = UNHEX('b22ce01c000140008000000000000001');
SET @dr2 = UNHEX('b22ce01c000140008000000000000002');
SET @dr3 = UNHEX('b22ce01c000140008000000000000003');
SET @dr4 = UNHEX('b22ce01c000140008000000000000004');
SET @dr5 = UNHEX('b22ce01c000140008000000000000005');
SET @dr6 = UNHEX('b22ce01c000140008000000000000006');
SET @re1 = UNHEX('b22ce01d000140008000000000000001');
SET @re2 = UNHEX('b22ce01d000140008000000000000002');
SET @re3 = UNHEX('b22ce01d000140008000000000000003');
SET @re4 = UNHEX('b22ce01d000140008000000000000004');
SET @re5 = UNHEX('b22ce01d000140008000000000000005');
SET @re6 = UNHEX('b22ce01d000140008000000000000006');
SET @rp1 = UNHEX('b22ce01e000140008000000000000001');
SET @rp2 = UNHEX('b22ce01e000140008000000000000002');
SET @rp3 = UNHEX('b22ce01e000140008000000000000003');
SET @rp4 = UNHEX('b22ce01e000140008000000000000004');
SET @rp5 = UNHEX('b22ce01e000140008000000000000005');
SET @rp6 = UNHEX('b22ce01e000140008000000000000006');
SET @hm1 = UNHEX('b22ce01f000140008000000000000001');
SET @hm2 = UNHEX('b22ce01f000140008000000000000002');
SET @hm3 = UNHEX('b22ce01f000140008000000000000003');
SET @hm4 = UNHEX('b22ce01f000140008000000000000004');
SET @hm5 = UNHEX('b22ce01f000140008000000000000005');
SET @hm6 = UNHEX('b22ce01f000140008000000000000006');
SET @ru1 = UNHEX('b22ce020000140008000000000000001');
SET @ru2 = UNHEX('b22ce020000140008000000000000002');
SET @ru3 = UNHEX('b22ce020000140008000000000000003');
SET @ru4 = UNHEX('b22ce020000140008000000000000004');
SET @ru5 = UNHEX('b22ce020000140008000000000000005');
SET @ru6 = UNHEX('b22ce020000140008000000000000006');
SET @se1 = UNHEX('b22ce021000140008000000000000001');
SET @se2 = UNHEX('b22ce021000140008000000000000002');
SET @se3 = UNHEX('b22ce021000140008000000000000003');
SET @se4 = UNHEX('b22ce021000140008000000000000004');
SET @se5 = UNHEX('b22ce021000140008000000000000005');
SET @se6 = UNHEX('b22ce021000140008000000000000006');
SET @sr1 = UNHEX('b22ce022000140008000000000000001');
SET @sr2 = UNHEX('b22ce022000140008000000000000002');
SET @sr3 = UNHEX('b22ce022000140008000000000000003');
SET @sr4 = UNHEX('b22ce022000140008000000000000004');
SET @sr5 = UNHEX('b22ce022000140008000000000000005');
SET @sr6 = UNHEX('b22ce022000140008000000000000006');
SET @sre1 = UNHEX('b22ce023000140008000000000000001');
SET @sre2 = UNHEX('b22ce023000140008000000000000002');
SET @sre3 = UNHEX('b22ce023000140008000000000000003');
SET @sre4 = UNHEX('b22ce023000140008000000000000004');
SET @sre5 = UNHEX('b22ce023000140008000000000000005');
SET @sre6 = UNHEX('b22ce023000140008000000000000006');
SET @ve1 = UNHEX('b22ce024000140008000000000000001');
SET @ve2 = UNHEX('b22ce024000140008000000000000002');
SET @ve3 = UNHEX('b22ce024000140008000000000000003');
SET @ve4 = UNHEX('b22ce024000140008000000000000004');
SET @ve5 = UNHEX('b22ce024000140008000000000000005');
SET @ve6 = UNHEX('b22ce024000140008000000000000006');
SET @vre1 = UNHEX('b22ce025000140008000000000000001');
SET @vre2 = UNHEX('b22ce025000140008000000000000002');
SET @vre3 = UNHEX('b22ce025000140008000000000000003');
SET @vre4 = UNHEX('b22ce025000140008000000000000004');
SET @vre5 = UNHEX('b22ce025000140008000000000000005');
SET @vre6 = UNHEX('b22ce025000140008000000000000006');
SET @w1 = UNHEX('b22ce026000140008000000000000001');
SET @w2 = UNHEX('b22ce026000140008000000000000002');
SET @w3 = UNHEX('b22ce026000140008000000000000003');
SET @w4 = UNHEX('b22ce026000140008000000000000004');
SET @w5 = UNHEX('b22ce026000140008000000000000005');
SET @w6 = UNHEX('b22ce026000140008000000000000006');
SET @zr1 = UNHEX('b22ce027000140008000000000000001');
SET @zr2 = UNHEX('b22ce027000140008000000000000002');
SET @zr3 = UNHEX('b22ce027000140008000000000000003');
SET @zr4 = UNHEX('b22ce027000140008000000000000004');
SET @zr5 = UNHEX('b22ce027000140008000000000000005');
SET @zr6 = UNHEX('b22ce027000140008000000000000006');
SET @ge1 = UNHEX('b22ce028000140008000000000000001');
SET @ge2 = UNHEX('b22ce028000140008000000000000002');
SET @ge3 = UNHEX('b22ce028000140008000000000000003');
SET @ge4 = UNHEX('b22ce028000140008000000000000004');
SET @ge5 = UNHEX('b22ce028000140008000000000000005');
SET @ge6 = UNHEX('b22ce028000140008000000000000006');
SET @tp1 = UNHEX('b22ce029000140008000000000000001');
SET @tp2 = UNHEX('b22ce029000140008000000000000002');
SET @tp3 = UNHEX('b22ce029000140008000000000000003');
SET @tp4 = UNHEX('b22ce029000140008000000000000004');
SET @tp5 = UNHEX('b22ce029000140008000000000000005');
SET @tp6 = UNHEX('b22ce029000140008000000000000006');
SET @prt1 = UNHEX('b22ce02a000140008000000000000001');
SET @prt2 = UNHEX('b22ce02a000140008000000000000002');
SET @prt3 = UNHEX('b22ce02a000140008000000000000003');
SET @prt4 = UNHEX('b22ce02a000140008000000000000004');
SET @prt5 = UNHEX('b22ce02a000140008000000000000005');
SET @prt6 = UNHEX('b22ce02a000140008000000000000006');

INSERT INTO geo_location (id, created_at, updated_at, address, district, province, latitude, longitude) VALUES
(@gd1, '2026-12-10 01:10:00.000000', '2026-12-10 01:10:00.000000', 'Megoda Kolonnawa Road, Kolonnawa', 'Colombo', 'Western', 6.9321, 79.8884),
(@gd2, '2026-12-10 01:11:00.000000', '2026-12-10 01:11:00.000000', 'Hospital Road slope, Ratnapura', 'Ratnapura', 'Sabaragamuwa', 6.6828, 80.3992),
(@gd3, '2026-12-10 01:12:00.000000', '2026-12-10 01:12:00.000000', 'Richmond Hill Road, Galle', 'Galle', 'Southern', 6.0368, 80.2170),
(@gd4, '2026-12-10 01:13:00.000000', '2026-12-10 01:13:00.000000', 'Trinco Road, Batticaloa', 'Batticaloa', 'Eastern', 7.7172, 81.7001),
(@gd5, '2026-12-10 01:14:00.000000', '2026-12-10 01:14:00.000000', 'Colombo Street, Kandy', 'Kandy', 'Central', 7.2931, 80.6350),
(@gd6, '2026-12-10 01:15:00.000000', '2026-12-10 01:15:00.000000', 'Maithripala Senanayake Mawatha, Anuradhapura', 'Anuradhapura', 'North Central', 8.3114, 80.4037),
(@gz1, '2026-12-10 01:20:00.000000', '2026-12-10 01:20:00.000000', 'Wellampitiya junction, Kolonnawa', 'Colombo', 'Western', 6.9268, 79.8961),
(@gz2, '2026-12-10 01:21:00.000000', '2026-12-10 01:21:00.000000', 'Getangama lane, Ratnapura', 'Ratnapura', 'Sabaragamuwa', 6.6784, 80.4055),
(@gz3, '2026-12-10 01:22:00.000000', '2026-12-10 01:22:00.000000', 'Kaluwella low land, Galle', 'Galle', 'Southern', 6.0412, 80.2118),
(@gz4, '2026-12-10 01:23:00.000000', '2026-12-10 01:23:00.000000', 'Kallady coastal belt, Batticaloa', 'Batticaloa', 'Eastern', 7.7126, 81.7064),
(@gz5, '2026-12-10 01:24:00.000000', '2026-12-10 01:24:00.000000', 'Dalada Veediya block, Kandy', 'Kandy', 'Central', 7.2974, 80.6402),
(@gz6, '2026-12-10 01:25:00.000000', '2026-12-10 01:25:00.000000', 'New Town housing, Anuradhapura', 'Anuradhapura', 'North Central', 8.3168, 80.4091),
(@gs1, '2026-12-10 01:30:00.000000', '2026-12-10 01:30:00.000000', 'Kolonnawa Maha Vidyalaya hall, Kolonnawa', 'Colombo', 'Western', 6.9354, 79.8837),
(@gs2, '2026-12-10 01:31:00.000000', '2026-12-10 01:31:00.000000', 'St. Luke school hall, Ratnapura', 'Ratnapura', 'Sabaragamuwa', 6.6871, 80.3938),
(@gs3, '2026-12-10 01:32:00.000000', '2026-12-10 01:32:00.000000', 'Richmond College hall, Galle', 'Galle', 'Southern', 6.0325, 80.2214),
(@gs4, '2026-12-10 01:33:00.000000', '2026-12-10 01:33:00.000000', 'Wesley school hall, Batticaloa', 'Batticaloa', 'Eastern', 7.7218, 81.6942),
(@gs5, '2026-12-10 01:34:00.000000', '2026-12-10 01:34:00.000000', 'Dharmaraja College hall, Kandy', 'Kandy', 'Central', 7.2886, 80.6295),
(@gs6, '2026-12-10 01:35:00.000000', '2026-12-10 01:35:00.000000', 'Anuradhapura Central College hall', 'Anuradhapura', 'North Central', 8.3062, 80.3984);

INSERT INTO disaster_event (id, created_at, updated_at, description, disaster_type, start_time, location_id, severity, status, end_time) VALUES
(@d1, '2026-12-10 06:00:00.000000', '2026-12-12 04:00:00.000000', 'Kelani river water entered ground-floor houses on Megoda Kolonnawa Road after overnight rain.', 'FLOOD', '2026-12-10 05:40:00.000000', @gd1, 'HIGH', 'ACTIVE', NULL),
(@d2, '2026-12-11 02:15:00.000000', '2026-12-11 08:00:00.000000', 'A slope failed above Hospital Road in Ratnapura and blocked the access lane.', 'LANDSLIDE', '2026-12-11 02:05:00.000000', @gd2, 'HIGH', 'ACTIVE', NULL),
(@d3, '2026-12-09 11:00:00.000000', '2026-12-13 09:30:00.000000', 'Gin river overflow reached Richmond Hill Road. Water is receding and roads are passable.', 'FLOOD', '2026-12-09 10:20:00.000000', @gd3, 'MEDIUM', 'CONTAINED', NULL),
(@d4, '2026-12-12 14:10:00.000000', '2026-12-12 16:00:00.000000', 'A coastal storm brought strong wind and power cuts along Trinco Road, Batticaloa.', 'STORM', '2026-12-12 13:50:00.000000', @gd4, 'MEDIUM', 'ACTIVE', NULL),
(@d5, '2026-12-08 08:40:00.000000', '2026-12-08 12:20:00.000000', 'A shop fire on Colombo Street, Kandy, was put out by the city fire unit. The building is closed.', 'FIRE', '2026-12-08 08:25:00.000000', @gd5, 'LOW', 'RESOLVED', '2026-12-08 11:55:00.000000'),
(@d6, '2026-12-13 03:10:00.000000', '2026-12-13 09:00:00.000000', 'A shallow earthquake cracked walls along Maithripala Senanayake Mawatha in Anuradhapura.', 'EARTHQUAKE', '2026-12-13 03:02:00.000000', @gd6, 'MEDIUM', 'ACTIVE', NULL);

INSERT INTO person (id, created_at, updated_at, name, phone, date_of_birth, approximate_age, notes, identity_status) VALUES
(@p1, '2026-12-10 06:20:00.000000', '2026-12-10 06:20:00.000000', 'Nimal Perera', '0774123081', '1984-04-12', 42, 'Head of a six-person household in Kolonnawa. Ground floor is under water.', 'VERIFIED'),
(@p2, '2026-12-11 02:40:00.000000', '2026-12-11 02:40:00.000000', 'Fathima Rizwana', '0758832146', '1991-09-03', 35, 'Called from Hospital Road after the slope failed. One child has a leg injury.', 'UNDER_VERIFICATION'),
(@p3, '2026-12-09 12:05:00.000000', '2026-12-09 12:05:00.000000', 'Kumari Jayasinghe', '0715562094', '1978-01-19', 48, 'Family moved upstairs in Galle and needs dry shelter.', 'VERIFIED'),
(@p4, '2026-12-12 14:40:00.000000', '2026-12-12 14:40:00.000000', 'Suresh Anton', '0762201843', '1996-06-28', 30, 'Fisherman displaced by the Batticaloa storm. Identity card was left in the house.', 'DETAILS_PENDING'),
(@p5, '2026-12-08 09:10:00.000000', '2026-12-08 09:10:00.000000', 'Sanduni Fernando', '0703349182', '1988-12-02', 37, 'Shop assistant from the Kandy fire. Smoke inhalation, now stable.', 'NEEDS_CORRECTION'),
(@p6, '2026-12-13 03:40:00.000000', '2026-12-13 03:40:00.000000', 'Chamari Wickramasinghe', '0719083344', '1982-07-15', 44, 'Family left a cracked house in Anuradhapura New Town after the earthquake.', 'VERIFIED');

INSERT INTO household (id, created_at, updated_at, household_type, composition_status) VALUES
(@h1, '2026-12-10 06:25:00.000000', '2026-12-10 06:25:00.000000', 'FAMILY', 'VERIFIED'),
(@h2, '2026-12-11 02:45:00.000000', '2026-12-11 02:45:00.000000', 'FAMILY', 'UNDER_VERIFICATION'),
(@h3, '2026-12-09 12:10:00.000000', '2026-12-09 12:10:00.000000', 'FAMILY', 'VERIFIED'),
(@h4, '2026-12-12 14:45:00.000000', '2026-12-12 14:45:00.000000', 'FAMILY', 'DETAILS_PENDING'),
(@h5, '2026-12-08 09:15:00.000000', '2026-12-08 09:15:00.000000', 'SINGLE_PERSON', 'NEEDS_CORRECTION'),
(@h6, '2026-12-13 03:45:00.000000', '2026-12-13 03:45:00.000000', 'FAMILY', 'VERIFIED');

INSERT INTO resource (id, created_at, updated_at, name, type, unit) VALUES
(@r1, '2026-12-07 04:00:00.000000', '2026-12-07 04:00:00.000000', 'Parboiled rice 5kg', 'FOOD', 'bag'),
(@r2, '2026-12-07 04:05:00.000000', '2026-12-07 04:05:00.000000', 'Drinking water 5L', 'WATER', 'bottle'),
(@r3, '2026-12-07 04:10:00.000000', '2026-12-07 04:10:00.000000', 'Wool blanket', 'BLANKETS', 'piece'),
(@r4, '2026-12-07 04:15:00.000000', '2026-12-07 04:15:00.000000', 'Basic first aid kit', 'FIRST_AID_KIT', 'kit'),
(@r5, '2026-12-07 04:20:00.000000', '2026-12-07 04:20:00.000000', 'Tarpaulin 4x6m', 'SHELTER_SUPPLIES', 'sheet'),
(@r6, '2026-12-07 04:25:00.000000', '2026-12-07 04:25:00.000000', 'Hygiene kit', 'HYGIENE_KIT', 'kit');

INSERT INTO household_member (id, created_at, updated_at, role, reason, joined_at, left_at, household_id, person_id, guardian_person_id) VALUES
(@hm1, '2026-12-10 06:26:00.000000', '2026-12-10 06:26:00.000000', 'HEAD', 'JOINED', '2026-12-10 06:26:00.000000', NULL, @h1, @p1, NULL),
(@hm2, '2026-12-11 02:46:00.000000', '2026-12-11 02:46:00.000000', 'HEAD', 'JOINED', '2026-12-11 02:46:00.000000', NULL, @h2, @p2, NULL),
(@hm3, '2026-12-09 12:11:00.000000', '2026-12-09 12:11:00.000000', 'HEAD', 'JOINED', '2026-12-09 12:11:00.000000', NULL, @h3, @p3, NULL),
(@hm4, '2026-12-12 14:46:00.000000', '2026-12-12 14:46:00.000000', 'HEAD', 'JOINED', '2026-12-12 14:46:00.000000', NULL, @h4, @p4, NULL),
(@hm5, '2026-12-08 09:16:00.000000', '2026-12-08 09:16:00.000000', 'HEAD', 'JOINED', '2026-12-08 09:16:00.000000', NULL, @h5, @p5, NULL),
(@hm6, '2026-12-13 03:46:00.000000', '2026-12-13 03:46:00.000000', 'HEAD', 'JOINED', '2026-12-13 03:46:00.000000', NULL, @h6, @p6, NULL);

INSERT INTO disaster_zone (id, created_at, updated_at, zone_name, disaster_event_id, location_id, affected_population, vulnerability_level, boundary_geojson) VALUES
(@z1, '2026-12-10 06:30:00.000000', '2026-12-10 06:30:00.000000', 'Kolonnawa flood pocket', @d1, @gz1, 4200, 'HIGH', '{"type":"Polygon","coordinates":[[[79.890,6.922],[79.902,6.922],[79.902,6.932],[79.890,6.932],[79.890,6.922]]]}'),
(@z2, '2026-12-11 03:00:00.000000', '2026-12-11 03:00:00.000000', 'Ratnapura Getangama slope', @d2, @gz2, 860, 'HIGH', '{"type":"Polygon","coordinates":[[[80.400,6.674],[80.412,6.674],[80.412,6.684],[80.400,6.684],[80.400,6.674]]]}'),
(@z3, '2026-12-09 12:20:00.000000', '2026-12-09 12:20:00.000000', 'Galle Kaluwella low land', @d3, @gz3, 1500, 'MEDIUM', '{"type":"Polygon","coordinates":[[[80.206,6.036],[80.218,6.036],[80.218,6.046],[80.206,6.046],[80.206,6.036]]]}'),
(@z4, '2026-12-12 15:00:00.000000', '2026-12-12 15:00:00.000000', 'Batticaloa Kallady belt', @d4, @gz4, 2300, 'MEDIUM', '{"type":"Polygon","coordinates":[[[81.700,7.708],[81.712,7.708],[81.712,7.718],[81.700,7.718],[81.700,7.708]]]}'),
(@z5, '2026-12-08 09:30:00.000000', '2026-12-08 09:30:00.000000', 'Kandy Dalada Veediya block', @d5, @gz5, 180, 'LOW', '{"type":"Polygon","coordinates":[[[80.636,7.293],[80.646,7.293],[80.646,7.302],[80.636,7.302],[80.636,7.293]]]}'),
(@z6, '2026-12-13 04:00:00.000000', '2026-12-13 04:00:00.000000', 'Anuradhapura New Town housing', @d6, @gz6, 940, 'MEDIUM', '{"type":"Polygon","coordinates":[[[80.404,8.312],[80.414,8.312],[80.414,8.322],[80.404,8.322],[80.404,8.312]]]}');

INSERT INTO inventory (id, created_at, updated_at, quantity_available, quantity_reserved, resource_id, location_id) VALUES
(@i1, '2026-12-07 02:00:00.000000', '2026-12-13 02:00:00.000000', 420, 0, @r1, @gs1),
(@i2, '2026-12-07 02:05:00.000000', '2026-12-13 02:05:00.000000', 760, 0, @r2, @gs3),
(@i3, '2026-12-07 02:10:00.000000', '2026-12-13 02:10:00.000000', 250, 0, @r3, @gs2),
(@i4, '2026-12-07 02:15:00.000000', '2026-12-13 02:15:00.000000', 90, 0, @r4, @gs4),
(@i5, '2026-12-07 02:20:00.000000', '2026-12-13 02:20:00.000000', 70, 0, @r5, @gs5),
(@i6, '2026-12-07 02:25:00.000000', '2026-12-13 02:25:00.000000', 110, 0, @r6, @gs6);

INSERT INTO victim_request (id, created_at, updated_at, assistance_type, victim_condition, contact_name, contact_number, description, emergency_type, number_of_people, priority_level, severity_score, status, disaster_event_id, location_id, location_accuracy, capture_source) VALUES
(@v1, '2026-12-10 06:35:00.000000', '2026-12-10 07:00:00.000000', 'RESCUE', 'INJURED', 'Nimal Perera', '0774123081', 'Six people are on the roof of a single-storey house in Kolonnawa. Water is at window height.', 'FLOOD', 6, 'CRITICAL', 91.5, 'PENDING', @d1, @gd1, 'EXACT', 'DEVICE_GPS'),
(@v2, '2026-12-11 02:50:00.000000', '2026-12-11 04:10:00.000000', 'MEDICAL', 'CRITICAL', 'Fathima Rizwana', '0758832146', 'A child has a suspected fracture after the Ratnapura slope failure. The lane is blocked by mud.', 'LANDSLIDE', 4, 'HIGH', 84.0, 'IN_PROGRESS', @d2, @gd2, 'EXACT', 'MANUAL_MAP'),
(@v3, '2026-12-09 12:30:00.000000', '2026-12-10 03:00:00.000000', 'SHELTER', 'STABLE', 'Kumari Jayasinghe', '0715562094', 'Three people in Galle need a dry place for the night. The house is flooded but everyone can walk.', 'FLOOD', 3, 'MEDIUM', 58.0, 'ASSIGNED', @d3, @gd3, 'EXACT', 'MANUAL_MAP'),
(@v4, '2026-12-12 15:10:00.000000', '2026-12-12 16:20:00.000000', 'EVACUATION', 'INJURED', 'Suresh Anton', '0762201843', 'Two people need evacuation from a damaged roof on Trinco Road. One has a cut from falling tin sheets.', 'STORM', 2, 'HIGH', 73.5, 'ASSIGNED', @d4, @gd4, 'EXACT', 'DEVICE_GPS'),
(@v5, '2026-12-08 09:20:00.000000', '2026-12-08 15:00:00.000000', 'BASIC_NEEDS', 'STABLE', 'Sanduni Fernando', '0703349182', 'One person from the Kandy fire needs cooked food and drinking water after the shop was closed.', 'FIRE', 1, 'LOW', 31.0, 'COMPLETED', @d5, @gd5, 'EXACT', 'MANUAL_MAP'),
(@v6, '2026-12-13 03:50:00.000000', '2026-12-13 05:10:00.000000', 'SHELTER', 'INJURED', 'Chamari Wickramasinghe', '0719083344', 'Four people left a cracked Anuradhapura house. One adult has a cut from falling plaster.', 'EARTHQUAKE', 4, 'HIGH', 76.0, 'ASSIGNED', @d6, @gd6, 'EXACT', 'DEVICE_GPS');

INSERT INTO request_person (id, created_at, updated_at, role, victim_request_id, person_id) VALUES
(@rp1, '2026-12-10 06:36:00.000000', '2026-12-10 06:36:00.000000', 'PRIMARY_CONTACT', @v1, @p1),
(@rp2, '2026-12-11 02:51:00.000000', '2026-12-11 02:51:00.000000', 'PRIMARY_CONTACT', @v2, @p2),
(@rp3, '2026-12-09 12:31:00.000000', '2026-12-09 12:31:00.000000', 'PRIMARY_CONTACT', @v3, @p3),
(@rp4, '2026-12-12 15:11:00.000000', '2026-12-12 15:11:00.000000', 'PRIMARY_CONTACT', @v4, @p4),
(@rp5, '2026-12-08 09:21:00.000000', '2026-12-08 09:21:00.000000', 'PRIMARY_CONTACT', @v5, @p5),
(@rp6, '2026-12-13 03:51:00.000000', '2026-12-13 03:51:00.000000', 'PRIMARY_CONTACT', @v6, @p6);

INSERT INTO victim_request_event (id, created_at, updated_at, event_type, message, victim_request_id, actor_id, change_kind, previous_latitude, previous_longitude, new_latitude, new_longitude, previous_accuracy, new_accuracy, capture_source, reason) VALUES
(@vre1, '2026-12-10 06:35:00.000000', '2026-12-10 06:35:00.000000', 'CREATED', 'Victim request registered from device GPS in Kolonnawa.', @v1, NULL, 'INITIAL_CAPTURE', NULL, NULL, 6.9321, 79.8884, NULL, 'EXACT', 'DEVICE_GPS', NULL),
(@vre2, '2026-12-11 02:50:00.000000', '2026-12-11 02:50:00.000000', 'CREATED', 'Victim request registered from a map pin in Ratnapura.', @v2, @actor, 'INITIAL_CAPTURE', NULL, NULL, 6.6828, 80.3992, NULL, 'EXACT', 'MANUAL_MAP', NULL),
(@vre3, '2026-12-09 12:30:00.000000', '2026-12-09 12:30:00.000000', 'CREATED', 'Victim request registered for the Galle flood household.', @v3, @actor, 'INITIAL_CAPTURE', NULL, NULL, 6.0368, 80.2170, NULL, 'EXACT', 'MANUAL_MAP', NULL),
(@vre4, '2026-12-12 15:10:00.000000', '2026-12-12 15:10:00.000000', 'STATUS_CHANGED', 'Batticaloa request assigned to the police rescue team.', @v4, @actor, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Officer assigned the evacuation.'),
(@vre5, '2026-12-08 15:00:00.000000', '2026-12-08 15:00:00.000000', 'STATUS_CHANGED', 'Kandy request marked completed after food and water were handed over.', @v5, @actor, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Recipient confirmed the handover.'),
(@vre6, '2026-12-13 03:50:00.000000', '2026-12-13 03:50:00.000000', 'CREATED', 'Victim request registered from device GPS in Anuradhapura.', @v6, NULL, 'INITIAL_CAPTURE', NULL, NULL, 8.3114, 80.4037, NULL, 'EXACT', 'DEVICE_GPS', NULL);

INSERT INTO rescue_team (id, created_at, updated_at, organization, phone, team_name, team_type, available, capacity) VALUES
(@t1, '2026-12-07 05:00:00.000000', '2026-12-12 04:00:00.000000', 'Sri Lanka Navy', '0112445366', 'Kolonnawa boat team', 'MILITARY', 1, 12),
(@t2, '2026-12-07 05:05:00.000000', '2026-12-11 04:00:00.000000', 'Colombo Fire Brigade', '0112422222', 'Kandy fire unit 4', 'FIRE_RESCUE', 1, 8),
(@t3, '2026-12-07 05:10:00.000000', '2026-12-11 05:00:00.000000', 'Sri Lanka Red Cross', '0112691095', 'Ratnapura medical team', 'MEDICAL', 0, 6),
(@t4, '2026-12-07 05:15:00.000000', '2026-12-12 16:00:00.000000', 'Sri Lanka Police', '0112444444', 'Batticaloa rescue patrol', 'POLICE', 1, 10),
(@t5, '2026-12-07 05:20:00.000000', '2026-12-10 08:00:00.000000', 'Sarvodaya', '0112655255', 'Galle shelter volunteers', 'VOLUNTEER', 1, 15),
(@t6, '2026-12-07 05:25:00.000000', '2026-12-13 06:00:00.000000', 'Civil Defence Force', '0112433705', 'Anuradhapura search team', 'NGO', 1, 10);

INSERT INTO rescue_mission (id, created_at, updated_at, notes, status, rescue_team_id, victim_request_id) VALUES
(@m1, '2026-12-10 07:10:00.000000', '2026-12-10 07:10:00.000000', 'Boat team is waiting for a clear channel along Megoda Kolonnawa Road.', 'PENDING', @t1, @v1),
(@m2, '2026-12-11 03:20:00.000000', '2026-12-11 05:40:00.000000', 'Medical team is moving the injured child toward Ratnapura hospital.', 'IN_PROGRESS', @t3, @v2),
(@m3, '2026-12-09 13:00:00.000000', '2026-12-10 04:30:00.000000', 'Volunteers walked the family to the Galle school shelter.', 'COMPLETED', @t5, @v3),
(@m4, '2026-12-12 15:30:00.000000', '2026-12-12 16:10:00.000000', 'Police patrol is en route to the damaged roof on Trinco Road.', 'IN_PROGRESS', @t4, @v4),
(@m5, '2026-12-08 09:40:00.000000', '2026-12-08 12:00:00.000000', 'Fire unit cleared Colombo Street. No further rescue is required.', 'COMPLETED', @t2, @v5),
(@m6, '2026-12-13 04:20:00.000000', '2026-12-13 05:30:00.000000', 'Search team is checking cracked houses in Anuradhapura New Town.', 'IN_PROGRESS', @t6, @v6);

INSERT INTO resource_reservation (id, created_at, updated_at, quantity, status, inventory_id, victim_request_id) VALUES
(@rv1, '2026-12-10 07:20:00.000000', '2026-12-10 09:00:00.000000', 40, 'ALLOCATED', @i1, @v1),
(@rv2, '2026-12-11 03:30:00.000000', '2026-12-11 06:00:00.000000', 25, 'ALLOCATED', @i2, @v2),
(@rv3, '2026-12-09 13:20:00.000000', '2026-12-10 05:00:00.000000', 30, 'ALLOCATED', @i3, @v3),
(@rv4, '2026-12-12 15:40:00.000000', '2026-12-12 16:30:00.000000', 15, 'ALLOCATED', @i4, @v4),
(@rv5, '2026-12-08 10:00:00.000000', '2026-12-08 11:30:00.000000', 10, 'CANCELLED', @i5, @v5),
(@rv6, '2026-12-13 04:40:00.000000', '2026-12-13 05:20:00.000000', 12, 'ALLOCATED', @i6, @v6);

INSERT INTO resource_movement (id, created_at, updated_at, movement_type, quantity, quantity_available_after, quantity_reserved_after, inventory_id, victim_request_id, reservation_id, actor_id, reason, transfer_id) VALUES
(@mv1, '2026-12-07 02:00:00.000000', '2026-12-07 02:00:00.000000', 'RECEIPT', 420, 420, 0, @i1, NULL, NULL, @actor, 'Opening count of rice bags at the Kolonnawa shelter store.', NULL),
(@mv2, '2026-12-07 02:05:00.000000', '2026-12-07 02:05:00.000000', 'RECEIPT', 760, 760, 0, @i2, NULL, NULL, @actor, 'Opening count of drinking-water bottles at the Galle store.', NULL),
(@mv3, '2026-12-07 02:10:00.000000', '2026-12-07 02:10:00.000000', 'RECEIPT', 250, 250, 0, @i3, NULL, NULL, @actor, 'Opening count of blankets at the Ratnapura store.', NULL),
(@mv4, '2026-12-07 02:15:00.000000', '2026-12-07 02:15:00.000000', 'RECEIPT', 90, 90, 0, @i4, NULL, NULL, @actor, 'Opening count of first aid kits at the Batticaloa store.', NULL),
(@mv5, '2026-12-07 02:20:00.000000', '2026-12-07 02:20:00.000000', 'RECEIPT', 70, 70, 0, @i5, NULL, NULL, @actor, 'Opening count of tarpaulins at the Kandy store.', NULL),
(@mv6, '2026-12-07 02:25:00.000000', '2026-12-07 02:25:00.000000', 'RECEIPT', 110, 110, 0, @i6, NULL, NULL, @actor, 'Opening count of hygiene kits at the Anuradhapura store.', NULL);

INSERT INTO rescue_mission_reservation (rescue_mission_id, reservation_id) VALUES
(@m1, @rv1),
(@m2, @rv2),
(@m3, @rv3),
(@m4, @rv4),
(@m5, @rv5),
(@m6, @rv6);

INSERT INTO rescue_update (id, created_at, updated_at, message, rescue_mission_id) VALUES
(@ru1, '2026-12-10 07:40:00.000000', '2026-12-10 07:40:00.000000', 'Navy boat is staged at the Kolonnawa bridge. The crew is waiting for the current to drop.', @m1),
(@ru2, '2026-12-11 04:15:00.000000', '2026-12-11 04:15:00.000000', 'Red Cross reached the blocked lane. The injured child is on a stretcher.', @m2),
(@ru3, '2026-12-10 04:35:00.000000', '2026-12-10 04:35:00.000000', 'Galle family checked in at the school shelter. Mission closed.', @m3),
(@ru4, '2026-12-12 16:15:00.000000', '2026-12-12 16:15:00.000000', 'Police patrol left the station toward Trinco Road with a first aid kit.', @m4),
(@ru5, '2026-12-08 11:50:00.000000', '2026-12-08 11:50:00.000000', 'Fire unit reported the Colombo Street building clear. No one remains inside.', @m5),
(@ru6, '2026-12-13 05:35:00.000000', '2026-12-13 05:35:00.000000', 'Search team marked two cracked houses empty and moved the family toward the college hall.', @m6);

INSERT INTO aid_package (id, created_at, updated_at, description, name, aid_package_type) VALUES
(@k1, '2026-12-07 03:00:00.000000', '2026-12-07 03:00:00.000000', 'Rice and dry rations for a family of five for three days.', 'Family dry ration', 'FOOD'),
(@k2, '2026-12-07 03:05:00.000000', '2026-12-07 03:05:00.000000', 'Sealed drinking water for a household with no piped supply.', 'Drinking water pack', 'WATER'),
(@k3, '2026-12-07 03:10:00.000000', '2026-12-07 03:10:00.000000', 'Blankets for people sleeping in a school hall.', 'Night blanket pack', 'BLANKETS'),
(@k4, '2026-12-07 03:15:00.000000', '2026-12-07 03:15:00.000000', 'Dressings, antiseptic, and oral rehydration for a field team.', 'Field first aid pouch', 'FIRST_AID_KIT'),
(@k5, '2026-12-07 03:20:00.000000', '2026-12-07 03:20:00.000000', 'Tarpaulin and rope for a temporary roof.', 'Temporary roof kit', 'SHELTER_SUPPLIES'),
(@k6, '2026-12-07 03:25:00.000000', '2026-12-07 03:25:00.000000', 'Soap, sanitary pads, and toothbrushes for a displaced household.', 'Family hygiene pack', 'HYGIENE_KIT');

INSERT INTO aid_package_item (id, created_at, updated_at, quantity, aid_package_id, resource_id) VALUES
(@pi1, '2026-12-07 03:01:00.000000', '2026-12-07 03:01:00.000000', 2, @k1, @r1),
(@pi2, '2026-12-07 03:06:00.000000', '2026-12-07 03:06:00.000000', 6, @k2, @r2),
(@pi3, '2026-12-07 03:11:00.000000', '2026-12-07 03:11:00.000000', 4, @k3, @r3),
(@pi4, '2026-12-07 03:16:00.000000', '2026-12-07 03:16:00.000000', 1, @k4, @r4),
(@pi5, '2026-12-07 03:21:00.000000', '2026-12-07 03:21:00.000000', 1, @k5, @r5),
(@pi6, '2026-12-07 03:26:00.000000', '2026-12-07 03:26:00.000000', 1, @k6, @r6);

INSERT INTO team_package_assignment (id, created_at, updated_at, package_count, status, notes, aid_package_id, rescue_team_id) VALUES
(@tp1, '2026-12-10 07:15:00.000000', '2026-12-10 07:15:00.000000', 2, 'ASSIGNED', 'Boat team is carrying family ration packs for the Kolonnawa roof rescue.', @k1, @t1),
(@tp2, '2026-12-11 03:25:00.000000', '2026-12-11 03:25:00.000000', 1, 'ASSIGNED', 'Medical team is carrying a water pack for the Ratnapura household.', @k2, @t3),
(@tp3, '2026-12-09 13:05:00.000000', '2026-12-10 04:40:00.000000', 1, 'COMPLETED', 'Volunteers handed the blanket pack at the Galle school shelter.', @k3, @t5),
(@tp4, '2026-12-12 15:35:00.000000', '2026-12-12 15:35:00.000000', 3, 'ASSIGNED', 'Police patrol is carrying first aid pouches to Trinco Road.', @k4, @t4),
(@tp5, '2026-12-08 09:45:00.000000', '2026-12-08 12:05:00.000000', 1, 'CANCELLED', 'Tarpaulin issue cancelled after the municipal crew covered the Kandy roof.', @k5, @t2),
(@tp6, '2026-12-13 04:25:00.000000', '2026-12-13 04:25:00.000000', 2, 'ASSIGNED', 'Search team is carrying hygiene packs for the Anuradhapura household.', @k6, @t6);

INSERT INTO donor (id, created_at, updated_at, email, name, phone, user_id) VALUES
(@n1, '2026-12-07 02:00:00.000000', '2026-12-07 02:00:00.000000', 'relief@redcross.lk', 'Sri Lanka Red Cross Society', '0112691095', NULL),
(@n2, '2026-12-07 02:10:00.000000', '2026-12-07 02:10:00.000000', 'relief@sarvodaya.lk', 'Sarvodaya Shramadana Society', '0112655255', NULL),
(@n3, '2026-12-07 02:20:00.000000', '2026-12-07 02:20:00.000000', 'foundation@masholdings.lk', 'MAS Holdings Foundation', '0112635300', NULL),
(@n4, '2026-12-07 02:30:00.000000', '2026-12-07 02:30:00.000000', 'foundation@keells.com', 'John Keells Foundation', '0112306000', NULL),
(@n5, '2026-12-07 02:40:00.000000', '2026-12-07 02:40:00.000000', 'care@dilmah.lk', 'Dilmah Conservation', '0114822000', NULL),
(@n6, '2026-12-07 02:50:00.000000', '2026-12-07 02:50:00.000000', 'aid@unicef.lk', 'UNICEF Sri Lanka', '0112768555', NULL);

INSERT INTO donation (id, created_at, updated_at, type, donor_id, status) VALUES
(@o1, '2026-12-07 04:00:00.000000', '2026-12-08 04:00:00.000000', 'GOODS', @n1, 'VERIFIED'),
(@o2, '2026-12-07 05:00:00.000000', '2026-12-08 06:00:00.000000', 'GOODS', @n2, 'VERIFIED'),
(@o3, '2026-12-08 03:00:00.000000', '2026-12-08 08:00:00.000000', 'MONEY', @n3, 'VERIFIED'),
(@o4, '2026-12-09 03:00:00.000000', '2026-12-09 03:00:00.000000', 'MONEY', @n4, 'PENDING'),
(@o5, '2026-12-10 03:00:00.000000', '2026-12-10 09:00:00.000000', 'GOODS', @n5, 'REJECTED'),
(@o6, '2026-12-11 03:00:00.000000', '2026-12-11 08:00:00.000000', 'GOODS', @n6, 'VERIFIED');

INSERT INTO donation_event (id, created_at, updated_at, event_type, message, donation_id) VALUES
(@oe1, '2026-12-08 04:00:00.000000', '2026-12-08 04:00:00.000000', 'VERIFIED', 'Red Cross rice donation counted at the Kolonnawa store.', @o1),
(@oe2, '2026-12-08 06:00:00.000000', '2026-12-08 06:00:00.000000', 'STOCK_RECEIVED', 'Sarvodaya water and blankets added to the Galle and Ratnapura stores.', @o2),
(@oe3, '2026-12-08 08:00:00.000000', '2026-12-08 08:00:00.000000', 'VERIFIED', 'MAS cash transfer matched the bank advice.', @o3),
(@oe4, '2026-12-09 03:00:00.000000', '2026-12-09 03:00:00.000000', 'REGISTERED', 'John Keells pledge recorded. Bank advice has not arrived.', @o4),
(@oe5, '2026-12-10 09:00:00.000000', '2026-12-10 09:00:00.000000', 'REJECTED', 'Dilmah tarpaulins were wet on arrival and could not be issued.', @o5),
(@oe6, '2026-12-11 08:00:00.000000', '2026-12-11 08:00:00.000000', 'STOCK_RECEIVED', 'UNICEF hygiene kits counted at the Anuradhapura store.', @o6);

INSERT INTO donation_item (id, created_at, updated_at, quantity, donation_id, resource_id, inventory_id) VALUES
(@oi1, '2026-12-08 04:10:00.000000', '2026-12-08 04:10:00.000000', 200, @o1, @r1, @i1),
(@oi2, '2026-12-08 06:10:00.000000', '2026-12-08 06:10:00.000000', 400, @o2, @r2, @i2),
(@oi3, '2026-12-08 06:20:00.000000', '2026-12-08 06:20:00.000000', 80, @o2, @r3, @i3),
(@oi4, '2026-12-08 04:20:00.000000', '2026-12-08 04:20:00.000000', 40, @o1, @r4, @i4),
(@oi5, '2026-12-10 03:20:00.000000', '2026-12-10 09:05:00.000000', 20, @o5, @r5, NULL),
(@oi6, '2026-12-11 08:10:00.000000', '2026-12-11 08:10:00.000000', 60, @o6, @r6, @i6);

INSERT INTO donation_payment (id, created_at, updated_at, amount, currency, payment_method, transaction_reference, donation_id, card_brand, card_last4, payment_status, gateway_payment_id, gateway_status_code) VALUES
(@op1, '2026-12-08 08:05:00.000000', '2026-12-08 08:05:00.000000', 250000, 'LKR', 'CARD', 'MAS-RELIEF-2026-1201', @o3, 'VISA', '4242', 'RECORDED', NULL, NULL),
(@op2, '2026-12-08 08:20:00.000000', '2026-12-08 08:20:00.000000', 75000, 'LKR', 'CASH', 'MAS-RELIEF-2026-1202', @o3, NULL, NULL, 'RECORDED', NULL, NULL),
(@op3, '2026-12-09 03:10:00.000000', '2026-12-09 03:10:00.000000', 500000, 'LKR', 'CARD', 'JK-FLOOD-2026-1201', @o4, 'MASTERCARD', '4444', 'RECORDED', NULL, NULL),
(@op4, '2026-12-09 03:25:00.000000', '2026-12-09 03:25:00.000000', 2000, 'USD', 'CARD', 'JK-FLOOD-2026-1202', @o4, 'VISA', '1111', 'RECORDED', NULL, NULL),
(@op5, '2026-12-08 09:00:00.000000', '2026-12-08 09:00:00.000000', 100000, 'LKR', 'CARD', 'MAS-RELIEF-2026-1203', @o3, 'VISA', '1881', 'RECORDED', NULL, NULL),
(@op6, '2026-12-09 04:00:00.000000', '2026-12-09 04:00:00.000000', 150000, 'LKR', 'CASH', 'JK-FLOOD-2026-1203', @o4, NULL, NULL, 'RECORDED', NULL, NULL);

INSERT INTO aid_distribution (id, created_at, updated_at, package_count, victim_request_id, aid_package_id, status, household_id, person_id) VALUES
(@ad1, '2026-12-10 09:00:00.000000', '2026-12-10 11:00:00.000000', 2, @v1, @k1, 'DELIVERED', NULL, @p1),
(@ad2, '2026-12-11 06:00:00.000000', '2026-12-11 07:30:00.000000', 1, @v2, @k2, 'DISPATCHED', @h2, NULL),
(@ad3, '2026-12-10 05:00:00.000000', '2026-12-10 06:10:00.000000', 1, @v3, @k3, 'CONFIRMED', NULL, @p3),
(@ad4, '2026-12-12 16:30:00.000000', '2026-12-12 16:45:00.000000', 3, @v4, @k4, 'ALLOCATED', @h4, NULL),
(@ad5, '2026-12-08 11:30:00.000000', '2026-12-08 12:10:00.000000', 1, @v5, @k5, 'CANCELLED', NULL, @p5),
(@ad6, '2026-12-13 05:20:00.000000', '2026-12-13 05:40:00.000000', 2, @v6, @k6, 'DISPATCHED', @h6, NULL);

INSERT INTO distribution_event (id, created_at, updated_at, event_type, message, distribution_id, actor_id, acknowledgement, acknowledgement_reason) VALUES
(@de1, '2026-12-10 11:00:00.000000', '2026-12-10 11:00:00.000000', 'DELIVERED', 'Two family ration packs handed to Nimal Perera at the Kolonnawa boat point.', @ad1, @actor, 'RECIPIENT', 'Recipient signed the paper issue note.'),
(@de2, '2026-12-11 07:30:00.000000', '2026-12-11 07:30:00.000000', 'DISPATCHED', 'Water pack left the Galle store with the Ratnapura medical team.', @ad2, @actor, 'OFFICER_AUTHORIZED', 'Road to the house is still blocked, so the team carries the pack.'),
(@de3, '2026-12-10 06:10:00.000000', '2026-12-10 06:10:00.000000', 'CONFIRMED', 'Blanket pack confirmed for the Galle school shelter.', @ad3, @actor, 'OFFICER_AUTHORIZED', 'Shelter manager confirmed the family is checked in.'),
(@de4, '2026-12-12 16:45:00.000000', '2026-12-12 16:45:00.000000', 'ALLOCATED', 'Three first aid pouches reserved for the Batticaloa patrol.', @ad4, @actor, NULL, NULL),
(@de5, '2026-12-08 12:10:00.000000', '2026-12-08 12:10:00.000000', 'CANCELLED', 'Tarpaulin issue cancelled. The Kandy building has a temporary municipal cover.', @ad5, @actor, 'OFFICER_AUTHORIZED', 'Municipal crew already covered the roof.'),
(@de6, '2026-12-13 05:40:00.000000', '2026-12-13 05:40:00.000000', 'DISPATCHED', 'Hygiene packs left the Anuradhapura store with the search team.', @ad6, @actor, 'OFFICER_AUTHORIZED', 'Family is moving to the college hall.');

INSERT INTO distribution_line (id, created_at, updated_at, planned_quantity, delivered_quantity, returned_quantity, written_off_quantity, reason, distribution_id, reservation_id, resource_id) VALUES
(@dl1, '2026-12-10 11:00:00.000000', '2026-12-10 11:00:00.000000', 40, 40, 0, 0, 'NONE', @ad1, @rv1, @r1),
(@dl2, '2026-12-11 07:30:00.000000', '2026-12-11 07:30:00.000000', 25, 25, 0, 0, 'NONE', @ad2, @rv2, @r2),
(@dl3, '2026-12-10 06:10:00.000000', '2026-12-10 06:10:00.000000', 30, 28, 0, 2, 'DAMAGED', @ad3, @rv3, @r3),
(@dl4, '2026-12-12 16:45:00.000000', '2026-12-12 16:45:00.000000', 15, 15, 0, 0, 'NONE', @ad4, @rv4, @r4),
(@dl5, '2026-12-08 12:10:00.000000', '2026-12-08 12:10:00.000000', 10, 0, 10, 0, 'SHORTAGE', @ad5, @rv5, @r5),
(@dl6, '2026-12-13 05:40:00.000000', '2026-12-13 05:40:00.000000', 12, 12, 0, 0, 'NONE', @ad6, @rv6, @r6);

INSERT INTO aid_distribution_reservation (distribution_id, reservation_id) VALUES
(@ad1, @rv1),
(@ad2, @rv2),
(@ad3, @rv3),
(@ad4, @rv4),
(@ad5, @rv5),
(@ad6, @rv6);

INSERT INTO alert (id, created_at, updated_at, active, message, severity, title, disaster_event_id) VALUES
(@a1, '2026-12-10 06:05:00.000000', '2026-12-10 06:05:00.000000', 1, 'Move to an upper floor. Do not walk through flowing water in Kolonnawa.', 'CRITICAL', 'Kolonnawa flood warning', @d1),
(@a2, '2026-12-11 02:20:00.000000', '2026-12-11 02:20:00.000000', 1, 'Stay off Hospital Road. Further slope movement is possible after rain.', 'HIGH', 'Ratnapura landslide warning', @d2),
(@a3, '2026-12-13 09:40:00.000000', '2026-12-13 09:40:00.000000', 1, 'Water is receding in Galle. Avoid damaged wells until they are tested.', 'MEDIUM', 'Galle flood contained', @d3),
(@a4, '2026-12-12 14:20:00.000000', '2026-12-12 14:20:00.000000', 1, 'Stay indoors along the Batticaloa coast until the wind drops.', 'HIGH', 'Batticaloa storm warning', @d4),
(@a5, '2026-12-08 12:30:00.000000', '2026-12-08 12:30:00.000000', 0, 'Colombo Street is open to pedestrians. The damaged shop remains closed.', 'LOW', 'Kandy fire cleared', @d5),
(@a6, '2026-12-13 03:15:00.000000', '2026-12-13 03:15:00.000000', 1, 'Stay out of cracked houses in Anuradhapura until an officer inspects them.', 'HIGH', 'Anuradhapura earthquake warning', @d6);

INSERT INTO damage_report (id, created_at, updated_at, affected_facilities, damage_type, description, estimated_cost, disaster_event_id) VALUES
(@dm1, '2026-12-10 10:00:00.000000', '2026-12-10 10:00:00.000000', 'Kolonnawa housing scheme and the Megoda access lane', 'HOUSING', 'About 180 ground-floor houses have water inside. Two lanes are closed to cars.', 45000000, @d1),
(@dm2, '2026-12-11 06:30:00.000000', '2026-12-11 06:30:00.000000', 'Hospital Road retaining slope', 'ROAD', 'Mud and rock cover one lane. The hospital ambulance bay is still reachable from the upper road.', 18000000, @d2),
(@dm3, '2026-12-10 08:00:00.000000', '2026-12-10 08:00:00.000000', 'Richmond Hill community wells', 'WATER_SUPPLY', 'Three wells are contaminated. Households are using bottled water.', 6500000, @d3),
(@dm4, '2026-12-12 18:00:00.000000', '2026-12-12 18:00:00.000000', 'Trinco Road power line and tin roofs', 'ELECTRICITY', 'A fallen line cut power to 60 houses. Several roofs lost sheets.', 9200000, @d4),
(@dm5, '2026-12-08 13:00:00.000000', '2026-12-08 13:00:00.000000', 'Colombo Street textile shop', 'COMMERCIAL', 'The ground-floor shop interior is smoke damaged. The upper floor is intact.', 3800000, @d5),
(@dm6, '2026-12-13 06:00:00.000000', '2026-12-13 06:00:00.000000', 'New Town houses and a cracked boundary wall', 'HOUSING', 'Twelve houses have wall cracks. One boundary wall fell onto a lane.', 12500000, @d6);

INSERT INTO disaster_event_history (id, created_at, updated_at, event_type, message, disaster_event_id, actor_id) VALUES
(@dh1, '2026-12-10 06:00:00.000000', '2026-12-10 06:00:00.000000', 'ACTIVATED', 'Kolonnawa flood marked active after the river gauge crossed the danger level.', @d1, @actor),
(@dh2, '2026-12-11 02:15:00.000000', '2026-12-11 02:15:00.000000', 'REGISTERED', 'Ratnapura landslide registered from the Hospital Road report.', @d2, @actor),
(@dh3, '2026-12-13 09:30:00.000000', '2026-12-13 09:30:00.000000', 'CONTAINED', 'Galle flood marked contained. Standing water remains in low gardens.', @d3, @actor),
(@dh4, '2026-12-12 14:10:00.000000', '2026-12-12 14:10:00.000000', 'ACTIVATED', 'Batticaloa storm marked active.', @d4, @actor),
(@dh5, '2026-12-08 12:20:00.000000', '2026-12-08 12:20:00.000000', 'RESOLVED', 'Kandy fire marked resolved after the fire unit stood down.', @d5, @actor),
(@dh6, '2026-12-13 03:10:00.000000', '2026-12-13 03:10:00.000000', 'ACTIVATED', 'Anuradhapura earthquake marked active after wall-crack reports.', @d6, @actor);

INSERT INTO disaster_residency (id, created_at, updated_at, residency, context, person_id, disaster_event_id) VALUES
(@dr1, '2026-12-10 06:40:00.000000', '2026-12-10 06:40:00.000000', 'RESIDENT', 'PERMANENT', @p1, @d1),
(@dr2, '2026-12-11 02:55:00.000000', '2026-12-11 02:55:00.000000', 'RESIDENT', 'PERMANENT', @p2, @d2),
(@dr3, '2026-12-09 12:40:00.000000', '2026-12-09 12:40:00.000000', 'RESIDENT', 'PERMANENT', @p3, @d3),
(@dr4, '2026-12-12 15:20:00.000000', '2026-12-12 15:20:00.000000', 'RESIDENT', 'TEMPORARY_WORKER', @p4, @d4),
(@dr5, '2026-12-08 09:25:00.000000', '2026-12-08 09:25:00.000000', 'NON_RESIDENT', 'VISITING', @p5, @d5),
(@dr6, '2026-12-13 03:55:00.000000', '2026-12-13 03:55:00.000000', 'RESIDENT', 'DISPLACED', @p6, @d6);

INSERT INTO residency_event (id, created_at, updated_at, previous_residency, new_residency, previous_context, new_context, person_id, disaster_event_id, actor_id) VALUES
(@re1, '2026-12-10 06:40:00.000000', '2026-12-10 06:40:00.000000', NULL, 'RESIDENT', NULL, 'PERMANENT', @p1, @d1, @actor),
(@re2, '2026-12-11 02:55:00.000000', '2026-12-11 02:55:00.000000', 'UNKNOWN', 'RESIDENT', NULL, 'PERMANENT', @p2, @d2, @actor),
(@re3, '2026-12-09 12:40:00.000000', '2026-12-09 12:40:00.000000', NULL, 'RESIDENT', NULL, 'PERMANENT', @p3, @d3, @actor),
(@re4, '2026-12-12 15:20:00.000000', '2026-12-12 15:20:00.000000', 'UNKNOWN', 'RESIDENT', 'VISITING', 'TEMPORARY_WORKER', @p4, @d4, @actor),
(@re5, '2026-12-08 09:25:00.000000', '2026-12-08 09:25:00.000000', NULL, 'NON_RESIDENT', NULL, 'VISITING', @p5, @d5, @actor),
(@re6, '2026-12-13 03:55:00.000000', '2026-12-13 03:55:00.000000', NULL, 'RESIDENT', 'PERMANENT', 'DISPLACED', @p6, @d6, @actor);

INSERT INTO shelter (id, created_at, updated_at, capacity, contact_number, current_occupancy, name, location_id, status, facilities) VALUES
(@s1, '2026-12-10 08:00:00.000000', '2026-12-10 12:00:00.000000', 250, '0112573481', 6, 'Kolonnawa Maha Vidyalaya hall', @gs1, 'OPEN', 'Drinking water, toilets, first aid corner'),
(@s2, '2026-12-11 04:00:00.000000', '2026-12-11 06:30:00.000000', 180, '0452223482', 4, 'Ratnapura St. Luke school hall', @gs2, 'OPEN', 'Mats, drinking water, volunteer kitchen'),
(@s3, '2026-12-09 14:00:00.000000', '2026-12-10 05:00:00.000000', 120, '0912233483', 3, 'Galle Richmond school shelter', @gs3, 'OPEN', 'Separate room for families, water tanks'),
(@s4, '2026-12-12 16:00:00.000000', '2026-12-12 17:00:00.000000', 90, '0652223484', 2, 'Batticaloa Wesley school hall', @gs4, 'OPEN', 'Generator, drinking water'),
(@s5, '2026-12-08 10:00:00.000000', '2026-12-08 16:00:00.000000', 80, '0812223485', 0, 'Kandy community centre', @gs5, 'CLOSED', 'Closed after the fire response ended'),
(@s6, '2026-12-13 04:30:00.000000', '2026-12-13 06:00:00.000000', 140, '0252223486', 4, 'Anuradhapura Central College hall', @gs6, 'OPEN', 'Mats, drinking water, first aid corner');

INSERT INTO shelter_event (id, created_at, updated_at, event_type, message, shelter_id, actor_id) VALUES
(@se1, '2026-12-10 08:00:00.000000', '2026-12-10 08:00:00.000000', 'OPENED', 'Kolonnawa school hall opened for flood-affected families.', @s1, @actor),
(@se2, '2026-12-11 04:00:00.000000', '2026-12-11 04:00:00.000000', 'OPENED', 'Ratnapura school hall opened after the slope failure.', @s2, @actor),
(@se3, '2026-12-09 14:00:00.000000', '2026-12-09 14:00:00.000000', 'OPENED', 'Galle school shelter opened for the night.', @s3, @actor),
(@se4, '2026-12-12 16:00:00.000000', '2026-12-12 16:00:00.000000', 'OPENED', 'Batticaloa school hall opened for the storm.', @s4, @actor),
(@se5, '2026-12-08 16:00:00.000000', '2026-12-08 16:00:00.000000', 'CLOSED', 'Kandy community centre closed after residents left.', @s5, @actor),
(@se6, '2026-12-13 04:30:00.000000', '2026-12-13 04:30:00.000000', 'OPENED', 'Anuradhapura college hall opened after the earthquake.', @s6, @actor);

INSERT INTO shelter_resident (id, created_at, updated_at, check_in_time, name, shelter_id, people_count, status, check_out_time, victim_request_id) VALUES
(@sr1, '2026-12-10 12:10:00.000000', '2026-12-10 12:10:00.000000', '2026-12-10 12:10:00.000000', 'Nimal Perera household', @s1, 6, 'CHECKED_IN', NULL, @v1),
(@sr2, '2026-12-11 06:40:00.000000', '2026-12-11 06:40:00.000000', '2026-12-11 06:40:00.000000', 'Fathima Rizwana household', @s2, 4, 'CHECKED_IN', NULL, @v2),
(@sr3, '2026-12-10 05:20:00.000000', '2026-12-10 05:20:00.000000', '2026-12-10 05:20:00.000000', 'Kumari Jayasinghe household', @s3, 3, 'CHECKED_IN', NULL, @v3),
(@sr4, '2026-12-12 17:10:00.000000', '2026-12-12 17:10:00.000000', '2026-12-12 17:10:00.000000', 'Suresh Anton household', @s4, 2, 'CHECKED_IN', NULL, @v4),
(@sr5, '2026-12-08 10:30:00.000000', '2026-12-08 16:00:00.000000', '2026-12-08 10:30:00.000000', 'Sanduni Fernando', @s5, 1, 'CHECKED_OUT', '2026-12-08 16:00:00.000000', @v5),
(@sr6, '2026-12-13 06:10:00.000000', '2026-12-13 06:10:00.000000', '2026-12-13 06:10:00.000000', 'Chamari Wickramasinghe household', @s6, 4, 'CHECKED_IN', NULL, @v6);

INSERT INTO shelter_resident_event (id, created_at, updated_at, event_type, message, shelter_resident_id, shelter_id, actor_id) VALUES
(@sre1, '2026-12-10 12:10:00.000000', '2026-12-10 12:10:00.000000', 'CHECKED_IN', 'Perera household checked in at Kolonnawa Maha Vidyalaya.', @sr1, @s1, @actor),
(@sre2, '2026-12-11 06:40:00.000000', '2026-12-11 06:40:00.000000', 'CHECKED_IN', 'Rizwana household checked in at Ratnapura St. Luke.', @sr2, @s2, @actor),
(@sre3, '2026-12-10 05:20:00.000000', '2026-12-10 05:20:00.000000', 'CHECKED_IN', 'Jayasinghe household checked in at the Galle school.', @sr3, @s3, @actor),
(@sre4, '2026-12-12 17:10:00.000000', '2026-12-12 17:10:00.000000', 'CHECKED_IN', 'Anton household checked in at Batticaloa Wesley.', @sr4, @s4, @actor),
(@sre5, '2026-12-08 16:00:00.000000', '2026-12-08 16:00:00.000000', 'CHECKED_OUT', 'Sanduni Fernando left the Kandy centre after the fire was cleared.', @sr5, @s5, @actor),
(@sre6, '2026-12-13 06:10:00.000000', '2026-12-13 06:10:00.000000', 'CHECKED_IN', 'Wickramasinghe household checked in at Anuradhapura Central College.', @sr6, @s6, @actor);

INSERT INTO verification_event (id, created_at, updated_at, previous_status, new_status, note, person_id, household_id, actor_id) VALUES
(@ve1, '2026-12-10 08:30:00.000000', '2026-12-10 08:30:00.000000', 'UNVERIFIED', 'VERIFIED', 'National identity card checked against the Kolonnawa household list.', @p1, NULL, @actor),
(@ve2, '2026-12-11 05:00:00.000000', '2026-12-11 05:00:00.000000', 'UNVERIFIED', 'UNDER_VERIFICATION', 'Ratnapura hospital admission slip is with the family. Card photo is pending.', @p2, NULL, @actor),
(@ve3, '2026-12-09 15:00:00.000000', '2026-12-09 15:00:00.000000', 'UNVERIFIED', 'VERIFIED', 'Galle grama niladhari confirmed the household.', NULL, @h3, @actor),
(@ve4, '2026-12-12 17:30:00.000000', '2026-12-12 17:30:00.000000', 'UNVERIFIED', 'DETAILS_PENDING', 'Batticaloa identity card was left in the damaged house.', @p4, NULL, @actor),
(@ve5, '2026-12-08 14:00:00.000000', '2026-12-08 14:00:00.000000', 'UNDER_VERIFICATION', 'NEEDS_CORRECTION', 'Kandy record used the shop name instead of the person name.', NULL, @h5, @actor),
(@ve6, '2026-12-13 06:20:00.000000', '2026-12-13 06:20:00.000000', 'UNVERIFIED', 'VERIFIED', 'Anuradhapura grama niladhari confirmed the New Town household.', @p6, NULL, @actor);

INSERT INTO weather_data (id, created_at, updated_at, humidity, rainfall, recorded_at, temperature, wind_speed, location_id) VALUES
(@w1, '2026-12-10 05:00:00.000000', '2026-12-10 05:00:00.000000', 94.0, 86.4, '2026-12-10 05:00:00.000000', 26.2, 18.0, @gd1),
(@w2, '2026-12-11 01:00:00.000000', '2026-12-11 01:00:00.000000', 96.0, 112.5, '2026-12-11 01:00:00.000000', 23.4, 12.0, @gd2),
(@w3, '2026-12-09 09:00:00.000000', '2026-12-09 09:00:00.000000', 91.0, 64.0, '2026-12-09 09:00:00.000000', 27.1, 22.0, @gd3),
(@w4, '2026-12-12 13:00:00.000000', '2026-12-12 13:00:00.000000', 88.0, 38.6, '2026-12-12 13:00:00.000000', 28.4, 54.0, @gd4),
(@w5, '2026-12-08 08:00:00.000000', '2026-12-08 08:00:00.000000', 74.0, 0.0, '2026-12-08 08:00:00.000000', 30.2, 14.0, @gd5),
(@w6, '2026-12-13 02:00:00.000000', '2026-12-13 02:00:00.000000', 71.0, 0.4, '2026-12-13 02:00:00.000000', 24.8, 9.0, @gd6);

INSERT INTO zone_risk_event (id, created_at, updated_at, previous_level, new_level, calculated_score, override_score, source, reason, disaster_zone_id, actor_id) VALUES
(@zr1, '2026-12-10 06:45:00.000000', '2026-12-10 06:45:00.000000', 'UNASSESSED', 'CRITICAL', 91.5, NULL, 'CALCULATED', 'High population and rising water in Kolonnawa.', @z1, @actor),
(@zr2, '2026-12-11 03:10:00.000000', '2026-12-11 03:10:00.000000', 'UNASSESSED', 'HIGH', 84.0, NULL, 'CALCULATED', 'Blocked hospital access and an injured child.', @z2, @actor),
(@zr3, '2026-12-13 09:45:00.000000', '2026-12-13 09:45:00.000000', 'HIGH', 'MEDIUM', 58.0, 58.0, 'MANUAL', 'Officer lowered the Galle zone after the water receded.', @z3, @actor),
(@zr4, '2026-12-12 15:30:00.000000', '2026-12-12 15:30:00.000000', 'UNASSESSED', 'HIGH', 73.5, NULL, 'CALCULATED', 'Strong wind and a fallen power line on Trinco Road.', @z4, @actor),
(@zr5, '2026-12-08 12:40:00.000000', '2026-12-08 12:40:00.000000', 'MEDIUM', 'LOW', 31.0, 31.0, 'MANUAL', 'Officer lowered the Kandy zone after the fire was put out.', @z5, @actor),
(@zr6, '2026-12-13 04:10:00.000000', '2026-12-13 04:10:00.000000', 'UNASSESSED', 'HIGH', 76.0, NULL, 'CALCULATED', 'Cracked houses and a fallen boundary wall in New Town.', @z6, @actor);

INSERT INTO geo_location_event (id, created_at, updated_at, previous_latitude, previous_longitude, previous_address, previous_district, previous_province, new_latitude, new_longitude, new_address, new_district, new_province, reason, geo_location_id, actor_id) VALUES
(@ge1, '2026-12-10 06:50:00.000000', '2026-12-10 06:50:00.000000', 6.9271, 79.8612, 'Colombo city centre', 'Colombo', 'Western', 6.9321, 79.8884, 'Megoda Kolonnawa Road, Kolonnawa', 'Colombo', 'Western', 'Officer moved the pin from the city centre to the flooded lane.', @gd1, @actor),
(@ge2, '2026-12-11 03:05:00.000000', '2026-12-11 03:05:00.000000', 6.6800, 80.3900, 'Ratnapura bus stand', 'Ratnapura', 'Sabaragamuwa', 6.6828, 80.3992, 'Hospital Road slope, Ratnapura', 'Ratnapura', 'Sabaragamuwa', 'Officer moved the pin to the failed slope.', @gd2, @actor),
(@ge3, '2026-12-09 12:15:00.000000', '2026-12-09 12:15:00.000000', 6.0330, 80.2170, 'Galle fort', 'Galle', 'Southern', 6.0368, 80.2170, 'Richmond Hill Road, Galle', 'Galle', 'Southern', 'Officer moved the pin from the fort to the flooded houses.', @gd3, @actor),
(@ge4, '2026-12-12 14:50:00.000000', '2026-12-12 14:50:00.000000', 7.7100, 81.6900, 'Batticaloa lagoon edge', 'Batticaloa', 'Eastern', 7.7172, 81.7001, 'Trinco Road, Batticaloa', 'Batticaloa', 'Eastern', 'Officer moved the pin to the damaged roofs.', @gd4, @actor),
(@ge5, '2026-12-08 09:05:00.000000', '2026-12-08 09:05:00.000000', 7.2900, 80.6330, 'Kandy lake', 'Kandy', 'Central', 7.2931, 80.6350, 'Colombo Street, Kandy', 'Kandy', 'Central', 'Officer moved the pin to the burnt shop.', @gd5, @actor),
(@ge6, '2026-12-13 03:20:00.000000', '2026-12-13 03:20:00.000000', 8.3350, 80.4100, 'Anuradhapura sacred city', 'Anuradhapura', 'North Central', 8.3114, 80.4037, 'Maithripala Senanayake Mawatha, Anuradhapura', 'Anuradhapura', 'North Central', 'Officer moved the pin to the cracked houses.', @gd6, @actor);

INSERT INTO password_reset_token (id, created_at, updated_at, token_hash, expires_at, used_at, user_id) VALUES
(@prt1, '2026-12-01 04:00:00.000000', '2026-12-01 04:10:00.000000', SHA2('used-demo-reset-1', 256), '2026-12-01 04:20:00.000000', '2026-12-01 04:10:00.000000', @toku1),
(@prt2, '2026-12-01 04:05:00.000000', '2026-12-01 04:15:00.000000', SHA2('used-demo-reset-2', 256), '2026-12-01 04:25:00.000000', '2026-12-01 04:15:00.000000', @toku2),
(@prt3, '2026-12-01 04:10:00.000000', '2026-12-01 04:20:00.000000', SHA2('used-demo-reset-3', 256), '2026-12-01 04:30:00.000000', '2026-12-01 04:20:00.000000', @toku3),
(@prt4, '2026-12-01 04:15:00.000000', '2026-12-01 04:25:00.000000', SHA2('used-demo-reset-4', 256), '2026-12-01 04:35:00.000000', '2026-12-01 04:25:00.000000', @toku4),
(@prt5, '2026-12-01 04:20:00.000000', '2026-12-01 04:30:00.000000', SHA2('used-demo-reset-5', 256), '2026-12-01 04:40:00.000000', '2026-12-01 04:30:00.000000', @toku5),
(@prt6, '2026-12-01 04:25:00.000000', '2026-12-01 04:35:00.000000', SHA2('used-demo-reset-6', 256), '2026-12-01 04:45:00.000000', '2026-12-01 04:35:00.000000', @toku6);

COMMIT;
