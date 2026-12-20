-- Realistic demonstration rows for the Docker database `drras`.
-- Adds 5 rows to every application table. Existing rows are left in place.
-- Safe to run again: it deletes only these seed ids, then inserts them.
-- flyway_schema_history is not touched.
--
-- Demonstration sign-in accounts. This file does not create an administrator.
-- The production administrator comes from ProdAdminBootstrap and uses a different id.
-- Deletes below match only these seed ids, so that administrator row is left in place.
--   kasun.silva        OFFICER   kasun.silva@drras.lk
--   malini.fernando    OFFICER   malini.fernando@drras.lk
--   ruwan.dias         OFFICER   ruwan.dias@drras.lk
--   nadeesha.perera    PUBLIC    nadeesha.perera@drras.lk
--   ahamed.nishan      PUBLIC    ahamed.nishan@drras.lk
-- Password for all five: DrrasDemo2026

SET NAMES utf8mb4;
START TRANSACTION;

-- Locations
SET @g1 = UNHEX('a11ce001000140008000000000000001');
SET @g2 = UNHEX('a11ce001000140008000000000000002');
SET @g3 = UNHEX('a11ce001000140008000000000000003');
SET @g4 = UNHEX('a11ce001000140008000000000000004');
SET @g5 = UNHEX('a11ce001000140008000000000000005');
-- Users
SET @u1 = UNHEX('a11ce002000140008000000000000001');
SET @u2 = UNHEX('a11ce002000140008000000000000002');
SET @u3 = UNHEX('a11ce002000140008000000000000003');
SET @u4 = UNHEX('a11ce002000140008000000000000004');
SET @u5 = UNHEX('a11ce002000140008000000000000005');
-- Disasters
SET @d1 = UNHEX('a11ce003000140008000000000000001');
SET @d2 = UNHEX('a11ce003000140008000000000000002');
SET @d3 = UNHEX('a11ce003000140008000000000000003');
SET @d4 = UNHEX('a11ce003000140008000000000000004');
SET @d5 = UNHEX('a11ce003000140008000000000000005');
-- People
SET @p1 = UNHEX('a11ce004000140008000000000000001');
SET @p2 = UNHEX('a11ce004000140008000000000000002');
SET @p3 = UNHEX('a11ce004000140008000000000000003');
SET @p4 = UNHEX('a11ce004000140008000000000000004');
SET @p5 = UNHEX('a11ce004000140008000000000000005');
-- Households
SET @h1 = UNHEX('a11ce005000140008000000000000001');
SET @h2 = UNHEX('a11ce005000140008000000000000002');
SET @h3 = UNHEX('a11ce005000140008000000000000003');
SET @h4 = UNHEX('a11ce005000140008000000000000004');
SET @h5 = UNHEX('a11ce005000140008000000000000005');
-- Resources
SET @r1 = UNHEX('a11ce006000140008000000000000001');
SET @r2 = UNHEX('a11ce006000140008000000000000002');
SET @r3 = UNHEX('a11ce006000140008000000000000003');
SET @r4 = UNHEX('a11ce006000140008000000000000004');
SET @r5 = UNHEX('a11ce006000140008000000000000005');
-- Inventory
SET @i1 = UNHEX('a11ce007000140008000000000000001');
SET @i2 = UNHEX('a11ce007000140008000000000000002');
SET @i3 = UNHEX('a11ce007000140008000000000000003');
SET @i4 = UNHEX('a11ce007000140008000000000000004');
SET @i5 = UNHEX('a11ce007000140008000000000000005');
-- Victim requests
SET @v1 = UNHEX('a11ce008000140008000000000000001');
SET @v2 = UNHEX('a11ce008000140008000000000000002');
SET @v3 = UNHEX('a11ce008000140008000000000000003');
SET @v4 = UNHEX('a11ce008000140008000000000000004');
SET @v5 = UNHEX('a11ce008000140008000000000000005');
-- Rescue teams and missions
SET @t1 = UNHEX('a11ce009000140008000000000000001');
SET @t2 = UNHEX('a11ce009000140008000000000000002');
SET @t3 = UNHEX('a11ce009000140008000000000000003');
SET @t4 = UNHEX('a11ce009000140008000000000000004');
SET @t5 = UNHEX('a11ce009000140008000000000000005');
SET @m1 = UNHEX('a11ce00a000140008000000000000001');
SET @m2 = UNHEX('a11ce00a000140008000000000000002');
SET @m3 = UNHEX('a11ce00a000140008000000000000003');
SET @m4 = UNHEX('a11ce00a000140008000000000000004');
SET @m5 = UNHEX('a11ce00a000140008000000000000005');
-- Aid packages and distributions
SET @k1 = UNHEX('a11ce00b000140008000000000000001');
SET @k2 = UNHEX('a11ce00b000140008000000000000002');
SET @k3 = UNHEX('a11ce00b000140008000000000000003');
SET @k4 = UNHEX('a11ce00b000140008000000000000004');
SET @k5 = UNHEX('a11ce00b000140008000000000000005');
SET @ad1 = UNHEX('a11ce013000140008000000000000001');
SET @ad2 = UNHEX('a11ce013000140008000000000000002');
SET @ad3 = UNHEX('a11ce013000140008000000000000003');
SET @ad4 = UNHEX('a11ce013000140008000000000000004');
SET @ad5 = UNHEX('a11ce013000140008000000000000005');
-- Donors and donations
SET @n1 = UNHEX('a11ce00c000140008000000000000001');
SET @n2 = UNHEX('a11ce00c000140008000000000000002');
SET @n3 = UNHEX('a11ce00c000140008000000000000003');
SET @n4 = UNHEX('a11ce00c000140008000000000000004');
SET @n5 = UNHEX('a11ce00c000140008000000000000005');
SET @o1 = UNHEX('a11ce00d000140008000000000000001');
SET @o2 = UNHEX('a11ce00d000140008000000000000002');
SET @o3 = UNHEX('a11ce00d000140008000000000000003');
SET @o4 = UNHEX('a11ce00d000140008000000000000004');
SET @o5 = UNHEX('a11ce00d000140008000000000000005');
-- Shelters and zones
SET @s1 = UNHEX('a11ce00e000140008000000000000001');
SET @s2 = UNHEX('a11ce00e000140008000000000000002');
SET @s3 = UNHEX('a11ce00e000140008000000000000003');
SET @s4 = UNHEX('a11ce00e000140008000000000000004');
SET @s5 = UNHEX('a11ce00e000140008000000000000005');
SET @z1 = UNHEX('a11ce00f000140008000000000000001');
SET @z2 = UNHEX('a11ce00f000140008000000000000002');
SET @z3 = UNHEX('a11ce00f000140008000000000000003');
SET @z4 = UNHEX('a11ce00f000140008000000000000004');
SET @z5 = UNHEX('a11ce00f000140008000000000000005');
-- Stock
SET @rv1 = UNHEX('a11ce010000140008000000000000001');
SET @rv2 = UNHEX('a11ce010000140008000000000000002');
SET @rv3 = UNHEX('a11ce010000140008000000000000003');
SET @rv4 = UNHEX('a11ce010000140008000000000000004');
SET @rv5 = UNHEX('a11ce010000140008000000000000005');
SET @mv1 = UNHEX('a11ce011000140008000000000000001');
SET @mv2 = UNHEX('a11ce011000140008000000000000002');
SET @mv3 = UNHEX('a11ce011000140008000000000000003');
SET @mv4 = UNHEX('a11ce011000140008000000000000004');
SET @mv5 = UNHEX('a11ce011000140008000000000000005');
-- Child rows
SET @pi1 = UNHEX('a11ce012000140008000000000000001');
SET @pi2 = UNHEX('a11ce012000140008000000000000002');
SET @pi3 = UNHEX('a11ce012000140008000000000000003');
SET @pi4 = UNHEX('a11ce012000140008000000000000004');
SET @pi5 = UNHEX('a11ce012000140008000000000000005');
SET @de1 = UNHEX('a11ce014000140008000000000000001');
SET @de2 = UNHEX('a11ce014000140008000000000000002');
SET @de3 = UNHEX('a11ce014000140008000000000000003');
SET @de4 = UNHEX('a11ce014000140008000000000000004');
SET @de5 = UNHEX('a11ce014000140008000000000000005');
SET @dl1 = UNHEX('a11ce015000140008000000000000001');
SET @dl2 = UNHEX('a11ce015000140008000000000000002');
SET @dl3 = UNHEX('a11ce015000140008000000000000003');
SET @dl4 = UNHEX('a11ce015000140008000000000000004');
SET @dl5 = UNHEX('a11ce015000140008000000000000005');
SET @oe1 = UNHEX('a11ce016000140008000000000000001');
SET @oe2 = UNHEX('a11ce016000140008000000000000002');
SET @oe3 = UNHEX('a11ce016000140008000000000000003');
SET @oe4 = UNHEX('a11ce016000140008000000000000004');
SET @oe5 = UNHEX('a11ce016000140008000000000000005');
SET @oi1 = UNHEX('a11ce017000140008000000000000001');
SET @oi2 = UNHEX('a11ce017000140008000000000000002');
SET @oi3 = UNHEX('a11ce017000140008000000000000003');
SET @oi4 = UNHEX('a11ce017000140008000000000000004');
SET @oi5 = UNHEX('a11ce017000140008000000000000005');
SET @op1 = UNHEX('a11ce018000140008000000000000001');
SET @op2 = UNHEX('a11ce018000140008000000000000002');
SET @op3 = UNHEX('a11ce018000140008000000000000003');
SET @op4 = UNHEX('a11ce018000140008000000000000004');
SET @op5 = UNHEX('a11ce018000140008000000000000005');
SET @a1 = UNHEX('a11ce019000140008000000000000001');
SET @a2 = UNHEX('a11ce019000140008000000000000002');
SET @a3 = UNHEX('a11ce019000140008000000000000003');
SET @a4 = UNHEX('a11ce019000140008000000000000004');
SET @a5 = UNHEX('a11ce019000140008000000000000005');
SET @dm1 = UNHEX('a11ce01a000140008000000000000001');
SET @dm2 = UNHEX('a11ce01a000140008000000000000002');
SET @dm3 = UNHEX('a11ce01a000140008000000000000003');
SET @dm4 = UNHEX('a11ce01a000140008000000000000004');
SET @dm5 = UNHEX('a11ce01a000140008000000000000005');
SET @dh1 = UNHEX('a11ce01b000140008000000000000001');
SET @dh2 = UNHEX('a11ce01b000140008000000000000002');
SET @dh3 = UNHEX('a11ce01b000140008000000000000003');
SET @dh4 = UNHEX('a11ce01b000140008000000000000004');
SET @dh5 = UNHEX('a11ce01b000140008000000000000005');
SET @dr1 = UNHEX('a11ce01c000140008000000000000001');
SET @dr2 = UNHEX('a11ce01c000140008000000000000002');
SET @dr3 = UNHEX('a11ce01c000140008000000000000003');
SET @dr4 = UNHEX('a11ce01c000140008000000000000004');
SET @dr5 = UNHEX('a11ce01c000140008000000000000005');
SET @re1 = UNHEX('a11ce01d000140008000000000000001');
SET @re2 = UNHEX('a11ce01d000140008000000000000002');
SET @re3 = UNHEX('a11ce01d000140008000000000000003');
SET @re4 = UNHEX('a11ce01d000140008000000000000004');
SET @re5 = UNHEX('a11ce01d000140008000000000000005');
SET @rp1 = UNHEX('a11ce01e000140008000000000000001');
SET @rp2 = UNHEX('a11ce01e000140008000000000000002');
SET @rp3 = UNHEX('a11ce01e000140008000000000000003');
SET @rp4 = UNHEX('a11ce01e000140008000000000000004');
SET @rp5 = UNHEX('a11ce01e000140008000000000000005');
SET @hm1 = UNHEX('a11ce01f000140008000000000000001');
SET @hm2 = UNHEX('a11ce01f000140008000000000000002');
SET @hm3 = UNHEX('a11ce01f000140008000000000000003');
SET @hm4 = UNHEX('a11ce01f000140008000000000000004');
SET @hm5 = UNHEX('a11ce01f000140008000000000000005');
SET @ru1 = UNHEX('a11ce020000140008000000000000001');
SET @ru2 = UNHEX('a11ce020000140008000000000000002');
SET @ru3 = UNHEX('a11ce020000140008000000000000003');
SET @ru4 = UNHEX('a11ce020000140008000000000000004');
SET @ru5 = UNHEX('a11ce020000140008000000000000005');
SET @se1 = UNHEX('a11ce021000140008000000000000001');
SET @se2 = UNHEX('a11ce021000140008000000000000002');
SET @se3 = UNHEX('a11ce021000140008000000000000003');
SET @se4 = UNHEX('a11ce021000140008000000000000004');
SET @se5 = UNHEX('a11ce021000140008000000000000005');
SET @sr1 = UNHEX('a11ce022000140008000000000000001');
SET @sr2 = UNHEX('a11ce022000140008000000000000002');
SET @sr3 = UNHEX('a11ce022000140008000000000000003');
SET @sr4 = UNHEX('a11ce022000140008000000000000004');
SET @sr5 = UNHEX('a11ce022000140008000000000000005');
SET @sre1 = UNHEX('a11ce023000140008000000000000001');
SET @sre2 = UNHEX('a11ce023000140008000000000000002');
SET @sre3 = UNHEX('a11ce023000140008000000000000003');
SET @sre4 = UNHEX('a11ce023000140008000000000000004');
SET @sre5 = UNHEX('a11ce023000140008000000000000005');
SET @ve1 = UNHEX('a11ce024000140008000000000000001');
SET @ve2 = UNHEX('a11ce024000140008000000000000002');
SET @ve3 = UNHEX('a11ce024000140008000000000000003');
SET @ve4 = UNHEX('a11ce024000140008000000000000004');
SET @ve5 = UNHEX('a11ce024000140008000000000000005');
SET @vre1 = UNHEX('a11ce025000140008000000000000001');
SET @vre2 = UNHEX('a11ce025000140008000000000000002');
SET @vre3 = UNHEX('a11ce025000140008000000000000003');
SET @vre4 = UNHEX('a11ce025000140008000000000000004');
SET @vre5 = UNHEX('a11ce025000140008000000000000005');
SET @w1 = UNHEX('a11ce026000140008000000000000001');
SET @w2 = UNHEX('a11ce026000140008000000000000002');
SET @w3 = UNHEX('a11ce026000140008000000000000003');
SET @w4 = UNHEX('a11ce026000140008000000000000004');
SET @w5 = UNHEX('a11ce026000140008000000000000005');
SET @zr1 = UNHEX('a11ce027000140008000000000000001');
SET @zr2 = UNHEX('a11ce027000140008000000000000002');
SET @zr3 = UNHEX('a11ce027000140008000000000000003');
SET @zr4 = UNHEX('a11ce027000140008000000000000004');
SET @zr5 = UNHEX('a11ce027000140008000000000000005');
SET @ge1 = UNHEX('a11ce028000140008000000000000001');
SET @ge2 = UNHEX('a11ce028000140008000000000000002');
SET @ge3 = UNHEX('a11ce028000140008000000000000003');
SET @ge4 = UNHEX('a11ce028000140008000000000000004');
SET @ge5 = UNHEX('a11ce028000140008000000000000005');

DELETE FROM aid_distribution_reservation WHERE distribution_id IN (@ad1, @ad2, @ad3, @ad4, @ad5) OR reservation_id IN (@rv1, @rv2, @rv3, @rv4, @rv5);
DELETE FROM rescue_mission_reservation WHERE rescue_mission_id IN (@m1, @m2, @m3, @m4, @m5) OR reservation_id IN (@rv1, @rv2, @rv3, @rv4, @rv5);
DELETE FROM distribution_line WHERE id IN (@dl1, @dl2, @dl3, @dl4, @dl5);
DELETE FROM distribution_event WHERE id IN (@de1, @de2, @de3, @de4, @de5);
DELETE FROM aid_distribution WHERE id IN (@ad1, @ad2, @ad3, @ad4, @ad5);
DELETE FROM rescue_update WHERE id IN (@ru1, @ru2, @ru3, @ru4, @ru5);
DELETE FROM rescue_mission WHERE id IN (@m1, @m2, @m3, @m4, @m5);
DELETE FROM donation_item WHERE id IN (@oi1, @oi2, @oi3, @oi4, @oi5);
DELETE FROM donation_payment WHERE id IN (@op1, @op2, @op3, @op4, @op5);
DELETE FROM donation_event WHERE id IN (@oe1, @oe2, @oe3, @oe4, @oe5);
DELETE FROM donation WHERE id IN (@o1, @o2, @o3, @o4, @o5);
DELETE FROM aid_package_item WHERE id IN (@pi1, @pi2, @pi3, @pi4, @pi5);
DELETE FROM resource_movement WHERE id IN (@mv1, @mv2, @mv3, @mv4, @mv5);
DELETE FROM resource_reservation WHERE id IN (@rv1, @rv2, @rv3, @rv4, @rv5);
DELETE FROM shelter_resident_event WHERE id IN (@sre1, @sre2, @sre3, @sre4, @sre5);
DELETE FROM shelter_resident WHERE id IN (@sr1, @sr2, @sr3, @sr4, @sr5);
DELETE FROM shelter_event WHERE id IN (@se1, @se2, @se3, @se4, @se5);
DELETE FROM victim_request_event WHERE id IN (@vre1, @vre2, @vre3, @vre4, @vre5);
DELETE FROM request_person WHERE id IN (@rp1, @rp2, @rp3, @rp4, @rp5);
DELETE FROM household_member WHERE id IN (@hm1, @hm2, @hm3, @hm4, @hm5);
DELETE FROM verification_event WHERE id IN (@ve1, @ve2, @ve3, @ve4, @ve5);
DELETE FROM residency_event WHERE id IN (@re1, @re2, @re3, @re4, @re5);
DELETE FROM disaster_residency WHERE id IN (@dr1, @dr2, @dr3, @dr4, @dr5);
DELETE FROM zone_risk_event WHERE id IN (@zr1, @zr2, @zr3, @zr4, @zr5);
DELETE FROM geo_location_event WHERE id IN (@ge1, @ge2, @ge3, @ge4, @ge5);
DELETE FROM alert WHERE id IN (@a1, @a2, @a3, @a4, @a5);
DELETE FROM damage_report WHERE id IN (@dm1, @dm2, @dm3, @dm4, @dm5);
DELETE FROM disaster_event_history WHERE id IN (@dh1, @dh2, @dh3, @dh4, @dh5);
DELETE FROM weather_data WHERE id IN (@w1, @w2, @w3, @w4, @w5);
DELETE FROM disaster_zone WHERE id IN (@z1, @z2, @z3, @z4, @z5);
DELETE FROM inventory WHERE id IN (@i1, @i2, @i3, @i4, @i5);
DELETE FROM shelter WHERE id IN (@s1, @s2, @s3, @s4, @s5);
DELETE FROM victim_request WHERE id IN (@v1, @v2, @v3, @v4, @v5);
DELETE FROM rescue_team WHERE id IN (@t1, @t2, @t3, @t4, @t5);
DELETE FROM aid_package WHERE id IN (@k1, @k2, @k3, @k4, @k5);
DELETE FROM donor WHERE id IN (@n1, @n2, @n3, @n4, @n5);
DELETE FROM household WHERE id IN (@h1, @h2, @h3, @h4, @h5);
DELETE FROM person WHERE id IN (@p1, @p2, @p3, @p4, @p5);
DELETE FROM resource WHERE id IN (@r1, @r2, @r3, @r4, @r5);
DELETE FROM disaster_event WHERE id IN (@d1, @d2, @d3, @d4, @d5);
DELETE FROM users WHERE id IN (@u1, @u2, @u3, @u4, @u5);
DELETE FROM geo_location WHERE id IN (@g1, @g2, @g3, @g4, @g5);

INSERT INTO geo_location (id, created_at, updated_at, address, district, province, latitude, longitude) VALUES
(@g1, '2026-11-26 01:10:00.000000', '2026-11-26 01:10:00.000000', 'Megoda Kolonnawa Road, Kolonnawa', 'Colombo', 'Western', 6.9284, 79.8912),
(@g2, '2026-11-26 01:20:00.000000', '2026-11-26 01:20:00.000000', 'Hospital Road, Ratnapura', 'Ratnapura', 'Sabaragamuwa', 6.6828, 80.3992),
(@g3, '2026-11-26 01:30:00.000000', '2026-11-26 01:30:00.000000', 'Richmond Hill Road, Galle', 'Galle', 'Southern', 6.0368, 80.2170),
(@g4, '2026-11-26 01:40:00.000000', '2026-11-26 01:40:00.000000', 'Trinco Road, Batticaloa', 'Batticaloa', 'Eastern', 7.7172, 81.7001),
(@g5, '2026-11-26 01:50:00.000000', '2026-11-26 01:50:00.000000', 'Prince Street, Pettah', 'Colombo', 'Western', 6.9396, 79.8541);

INSERT INTO users (id, created_at, updated_at, active, email, password, phone, role, username, token_version) VALUES
(@u1, '2026-11-20 03:00:00.000000', '2026-11-20 03:00:00.000000', 1, 'kasun.silva@drras.lk', '$2b$10$xTWf1wZTzFUIaaeRRKIZ4ebDk..sLvF3wX3mPKd9FYj6vjBgHXPfa', '0773102201', 'OFFICER', 'kasun.silva', 0),
(@u2, '2026-11-20 03:05:00.000000', '2026-11-20 03:05:00.000000', 1, 'malini.fernando@drras.lk', '$2b$10$xTWf1wZTzFUIaaeRRKIZ4ebDk..sLvF3wX3mPKd9FYj6vjBgHXPfa', '0773102202', 'OFFICER', 'malini.fernando', 0),
(@u3, '2026-11-20 03:10:00.000000', '2026-11-20 03:10:00.000000', 1, 'ruwan.dias@drras.lk', '$2b$10$xTWf1wZTzFUIaaeRRKIZ4ebDk..sLvF3wX3mPKd9FYj6vjBgHXPfa', '0773102203', 'OFFICER', 'ruwan.dias', 0),
(@u4, '2026-11-20 03:15:00.000000', '2026-11-20 03:15:00.000000', 1, 'nadeesha.perera@drras.lk', '$2b$10$xTWf1wZTzFUIaaeRRKIZ4ebDk..sLvF3wX3mPKd9FYj6vjBgHXPfa', '0773102204', 'PUBLIC', 'nadeesha.perera', 0),
(@u5, '2026-11-20 03:20:00.000000', '2026-11-20 03:20:00.000000', 1, 'ahamed.nishan@drras.lk', '$2b$10$xTWf1wZTzFUIaaeRRKIZ4ebDk..sLvF3wX3mPKd9FYj6vjBgHXPfa', '0773102205', 'PUBLIC', 'ahamed.nishan', 0);

INSERT INTO disaster_event (id, created_at, updated_at, description, disaster_type, start_time, location_id, severity, status, end_time) VALUES
(@d1, '2026-11-26 06:00:00.000000', '2026-11-28 04:00:00.000000', 'Kelani river water entered ground-floor houses in Kolonnawa after overnight rain.', 'FLOOD', '2026-11-26 05:40:00.000000', @g1, 'HIGH', 'ACTIVE', NULL),
(@d2, '2026-11-27 02:15:00.000000', '2026-11-27 08:00:00.000000', 'A slope failed above Hospital Road in Ratnapura and blocked the access lane.', 'LANDSLIDE', '2026-11-27 02:05:00.000000', @g2, 'HIGH', 'ACTIVE', NULL),
(@d3, '2026-11-25 11:00:00.000000', '2026-11-29 09:30:00.000000', 'Gin river overflow reached Richmond Hill Road. Water is receding and roads are passable.', 'FLOOD', '2026-11-25 10:20:00.000000', @g3, 'MEDIUM', 'CONTAINED', NULL),
(@d4, '2026-11-28 14:10:00.000000', '2026-11-28 16:00:00.000000', 'A coastal storm brought strong wind and power cuts along Trinco Road, Batticaloa.', 'STORM', '2026-11-28 13:50:00.000000', @g4, 'MEDIUM', 'ACTIVE', NULL),
(@d5, '2026-11-24 08:40:00.000000', '2026-11-24 12:20:00.000000', 'A shop fire on Prince Street, Pettah, was put out by the city fire unit. The building is closed.', 'FIRE', '2026-11-24 08:25:00.000000', @g5, 'LOW', 'RESOLVED', '2026-11-24 11:55:00.000000');

INSERT INTO person (id, created_at, updated_at, name, phone, date_of_birth, approximate_age, notes, identity_status) VALUES
(@p1, '2026-11-26 06:20:00.000000', '2026-11-26 06:20:00.000000', 'Nimal Perera', '0774123081', '1984-04-12', 42, 'Head of a six-person household in Kolonnawa. Ground floor is under water.', 'VERIFIED'),
(@p2, '2026-11-27 02:40:00.000000', '2026-11-27 02:40:00.000000', 'Fathima Rizwana', '0758832146', '1991-09-03', 35, 'Called from Hospital Road after the slope failed. One child has a leg injury.', 'UNDER_VERIFICATION'),
(@p3, '2026-11-25 12:05:00.000000', '2026-11-25 12:05:00.000000', 'Kumari Jayasinghe', '0715562094', '1978-01-19', 48, 'Family moved upstairs in Galle and needs dry shelter.', 'VERIFIED'),
(@p4, '2026-11-28 14:40:00.000000', '2026-11-28 14:40:00.000000', 'Suresh Anton', '0762201843', '1996-06-28', 30, 'Fisherman displaced by the Batticaloa storm. Identity card was left in the house.', 'DETAILS_PENDING'),
(@p5, '2026-11-24 09:10:00.000000', '2026-11-24 09:10:00.000000', 'Sanduni Fernando', '0703349182', '1988-12-02', 37, 'Shop assistant from the Pettah fire. Smoke inhalation, now stable.', 'NEEDS_CORRECTION');

INSERT INTO household (id, created_at, updated_at, household_type, composition_status) VALUES
(@h1, '2026-11-26 06:25:00.000000', '2026-11-26 06:25:00.000000', 'FAMILY', 'VERIFIED'),
(@h2, '2026-11-27 02:45:00.000000', '2026-11-27 02:45:00.000000', 'FAMILY', 'UNDER_VERIFICATION'),
(@h3, '2026-11-25 12:10:00.000000', '2026-11-25 12:10:00.000000', 'FAMILY', 'VERIFIED'),
(@h4, '2026-11-28 14:45:00.000000', '2026-11-28 14:45:00.000000', 'FAMILY', 'DETAILS_PENDING'),
(@h5, '2026-11-24 09:15:00.000000', '2026-11-24 09:15:00.000000', 'SINGLE_PERSON', 'NEEDS_CORRECTION');

INSERT INTO resource (id, created_at, updated_at, name, type, unit) VALUES
(@r1, '2026-11-20 04:00:00.000000', '2026-11-20 04:00:00.000000', 'Parboiled rice 5kg', 'FOOD', 'bag'),
(@r2, '2026-11-20 04:05:00.000000', '2026-11-20 04:05:00.000000', 'Drinking water 5L', 'WATER', 'bottle'),
(@r3, '2026-11-20 04:10:00.000000', '2026-11-20 04:10:00.000000', 'Wool blanket', 'BLANKETS', 'piece'),
(@r4, '2026-11-20 04:15:00.000000', '2026-11-20 04:15:00.000000', 'Basic first aid kit', 'FIRST_AID_KIT', 'kit'),
(@r5, '2026-11-20 04:20:00.000000', '2026-11-20 04:20:00.000000', 'Tarpaulin 4x6m', 'SHELTER_SUPPLIES', 'sheet');

INSERT INTO household_member (id, created_at, updated_at, role, reason, joined_at, left_at, household_id, person_id, guardian_person_id) VALUES
(@hm1, '2026-11-26 06:26:00.000000', '2026-11-26 06:26:00.000000', 'HEAD', 'JOINED', '2026-11-26 06:26:00.000000', NULL, @h1, @p1, NULL),
(@hm2, '2026-11-27 02:46:00.000000', '2026-11-27 02:46:00.000000', 'HEAD', 'JOINED', '2026-11-27 02:46:00.000000', NULL, @h2, @p2, NULL),
(@hm3, '2026-11-25 12:11:00.000000', '2026-11-25 12:11:00.000000', 'HEAD', 'JOINED', '2026-11-25 12:11:00.000000', NULL, @h3, @p3, NULL),
(@hm4, '2026-11-28 14:46:00.000000', '2026-11-28 14:46:00.000000', 'HEAD', 'JOINED', '2026-11-28 14:46:00.000000', NULL, @h4, @p4, NULL),
(@hm5, '2026-11-24 09:16:00.000000', '2026-11-24 09:16:00.000000', 'HEAD', 'JOINED', '2026-11-24 09:16:00.000000', NULL, @h5, @p5, NULL);

INSERT INTO disaster_zone (id, created_at, updated_at, zone_name, disaster_event_id, location_id, affected_population, vulnerability_level, boundary_geojson) VALUES
(@z1, '2026-11-26 06:30:00.000000', '2026-11-26 06:30:00.000000', 'Kolonnawa flood pocket', @d1, @g1, 4200, 'HIGH', '{"type":"Polygon","coordinates":[[[79.882,6.920],[79.900,6.920],[79.900,6.938],[79.882,6.938],[79.882,6.920]]]}'),
(@z2, '2026-11-27 03:00:00.000000', '2026-11-27 03:00:00.000000', 'Ratnapura Hospital Road slope', @d2, @g2, 860, 'HIGH', '{"type":"Polygon","coordinates":[[[80.392,6.676],[80.406,6.676],[80.406,6.690],[80.392,6.690],[80.392,6.676]]]}'),
(@z3, '2026-11-25 12:20:00.000000', '2026-11-25 12:20:00.000000', 'Galle Richmond Hill low land', @d3, @g3, 1500, 'MEDIUM', '{"type":"Polygon","coordinates":[[[80.208,6.028],[80.226,6.028],[80.226,6.046],[80.208,6.046],[80.208,6.028]]]}'),
(@z4, '2026-11-28 15:00:00.000000', '2026-11-28 15:00:00.000000', 'Batticaloa coastal belt', @d4, @g4, 2300, 'MEDIUM', '{"type":"Polygon","coordinates":[[[81.690,7.708],[81.710,7.708],[81.710,7.726],[81.690,7.726],[81.690,7.708]]]}'),
(@z5, '2026-11-24 09:30:00.000000', '2026-11-24 09:30:00.000000', 'Pettah Prince Street block', @d5, @g5, 180, 'LOW', '{"type":"Polygon","coordinates":[[[79.848,6.934],[79.860,6.934],[79.860,6.946],[79.848,6.946],[79.848,6.934]]]}');

INSERT INTO inventory (id, created_at, updated_at, quantity_available, quantity_reserved, resource_id, location_id) VALUES
(@i1, '2026-11-21 02:00:00.000000', '2026-11-29 02:00:00.000000', 420, 0, @r1, @g1),
(@i2, '2026-11-21 02:05:00.000000', '2026-11-29 02:05:00.000000', 760, 0, @r2, @g3),
(@i3, '2026-11-21 02:10:00.000000', '2026-11-29 02:10:00.000000', 250, 0, @r3, @g2),
(@i4, '2026-11-21 02:15:00.000000', '2026-11-29 02:15:00.000000', 90, 0, @r4, @g4),
(@i5, '2026-11-21 02:20:00.000000', '2026-11-29 02:20:00.000000', 70, 0, @r5, @g5);

INSERT INTO victim_request (id, created_at, updated_at, assistance_type, victim_condition, contact_name, contact_number, description, emergency_type, number_of_people, priority_level, severity_score, status, disaster_event_id, location_id, location_accuracy, capture_source) VALUES
(@v1, '2026-11-26 06:35:00.000000', '2026-11-26 07:00:00.000000', 'RESCUE', 'INJURED', 'Nimal Perera', '0774123081', 'Six people are on the roof of a single-storey house in Kolonnawa. Water is at window height.', 'FLOOD', 6, 'CRITICAL', 91.5, 'PENDING', @d1, @g1, 'EXACT', 'DEVICE_GPS'),
(@v2, '2026-11-27 02:50:00.000000', '2026-11-27 04:10:00.000000', 'MEDICAL', 'CRITICAL', 'Fathima Rizwana', '0758832146', 'A child has a suspected fracture after the Ratnapura slope failure. The lane is blocked by mud.', 'LANDSLIDE', 4, 'HIGH', 84.0, 'IN_PROGRESS', @d2, @g2, 'EXACT', 'MANUAL_MAP'),
(@v3, '2026-11-25 12:30:00.000000', '2026-11-26 03:00:00.000000', 'SHELTER', 'STABLE', 'Kumari Jayasinghe', '0715562094', 'Three people in Galle need a dry place for the night. The house is flooded but everyone can walk.', 'FLOOD', 3, 'MEDIUM', 58.0, 'ASSIGNED', @d3, @g3, 'EXACT', 'MANUAL_MAP'),
(@v4, '2026-11-28 15:10:00.000000', '2026-11-28 16:20:00.000000', 'EVACUATION', 'INJURED', 'Suresh Anton', '0762201843', 'Two people need evacuation from a damaged roof on Trinco Road. One has a cut from falling tin sheets.', 'STORM', 2, 'HIGH', 73.5, 'ASSIGNED', @d4, @g4, 'EXACT', 'DEVICE_GPS'),
(@v5, '2026-11-24 09:20:00.000000', '2026-11-24 15:00:00.000000', 'BASIC_NEEDS', 'STABLE', 'Sanduni Fernando', '0703349182', 'One person from the Pettah fire needs cooked food and drinking water after the shop was closed.', 'FIRE', 1, 'LOW', 31.0, 'COMPLETED', @d5, @g5, 'EXACT', 'MANUAL_MAP');

INSERT INTO request_person (id, created_at, updated_at, role, victim_request_id, person_id) VALUES
(@rp1, '2026-11-26 06:36:00.000000', '2026-11-26 06:36:00.000000', 'PRIMARY_CONTACT', @v1, @p1),
(@rp2, '2026-11-27 02:51:00.000000', '2026-11-27 02:51:00.000000', 'PRIMARY_CONTACT', @v2, @p2),
(@rp3, '2026-11-25 12:31:00.000000', '2026-11-25 12:31:00.000000', 'PRIMARY_CONTACT', @v3, @p3),
(@rp4, '2026-11-28 15:11:00.000000', '2026-11-28 15:11:00.000000', 'PRIMARY_CONTACT', @v4, @p4),
(@rp5, '2026-11-24 09:21:00.000000', '2026-11-24 09:21:00.000000', 'PRIMARY_CONTACT', @v5, @p5);

INSERT INTO victim_request_event (id, created_at, updated_at, event_type, message, victim_request_id, actor_id, change_kind, previous_latitude, previous_longitude, new_latitude, new_longitude, previous_accuracy, new_accuracy, capture_source, reason) VALUES
(@vre1, '2026-11-26 06:35:00.000000', '2026-11-26 06:35:00.000000', 'CREATED', 'Victim request registered from device GPS in Kolonnawa.', @v1, NULL, 'INITIAL_CAPTURE', NULL, NULL, 6.9284, 79.8912, NULL, 'EXACT', 'DEVICE_GPS', NULL),
(@vre2, '2026-11-27 02:50:00.000000', '2026-11-27 02:50:00.000000', 'CREATED', 'Victim request registered from a map pin in Ratnapura.', @v2, @u1, 'INITIAL_CAPTURE', NULL, NULL, 6.6828, 80.3992, NULL, 'EXACT', 'MANUAL_MAP', NULL),
(@vre3, '2026-11-25 12:30:00.000000', '2026-11-25 12:30:00.000000', 'CREATED', 'Victim request registered for the Galle flood household.', @v3, @u2, 'INITIAL_CAPTURE', NULL, NULL, 6.0368, 80.2170, NULL, 'EXACT', 'MANUAL_MAP', NULL),
(@vre4, '2026-11-28 15:10:00.000000', '2026-11-28 15:10:00.000000', 'STATUS_CHANGED', 'Batticaloa request assigned to the police rescue team.', @v4, @u1, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Officer assigned the evacuation.'),
(@vre5, '2026-11-24 15:00:00.000000', '2026-11-24 15:00:00.000000', 'STATUS_CHANGED', 'Pettah request marked completed after food and water were handed over.', @v5, @u2, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'Recipient confirmed the handover.');

INSERT INTO rescue_team (id, created_at, updated_at, organization, phone, team_name, team_type, available, capacity) VALUES
(@t1, '2026-11-20 05:00:00.000000', '2026-11-28 04:00:00.000000', 'Sri Lanka Navy', '0112445366', 'Kolonnawa boat team', 'MILITARY', 1, 12),
(@t2, '2026-11-20 05:05:00.000000', '2026-11-27 04:00:00.000000', 'Colombo Fire Brigade', '0112422222', 'Pettah fire unit 4', 'FIRE_RESCUE', 1, 8),
(@t3, '2026-11-20 05:10:00.000000', '2026-11-27 05:00:00.000000', 'Sri Lanka Red Cross', '0112691095', 'Ratnapura medical team', 'MEDICAL', 0, 6),
(@t4, '2026-11-20 05:15:00.000000', '2026-11-28 16:00:00.000000', 'Sri Lanka Police', '0112444444', 'Batticaloa rescue patrol', 'POLICE', 1, 10),
(@t5, '2026-11-20 05:20:00.000000', '2026-11-26 08:00:00.000000', 'Sarvodaya', '0112655255', 'Galle shelter volunteers', 'VOLUNTEER', 1, 15);

INSERT INTO rescue_mission (id, created_at, updated_at, notes, status, rescue_team_id, victim_request_id) VALUES
(@m1, '2026-11-26 07:10:00.000000', '2026-11-26 07:10:00.000000', 'Boat team is waiting for a clear channel along Megoda Kolonnawa Road.', 'PENDING', @t1, @v1),
(@m2, '2026-11-27 03:20:00.000000', '2026-11-27 05:40:00.000000', 'Medical team is moving the injured child toward Ratnapura hospital.', 'IN_PROGRESS', @t3, @v2),
(@m3, '2026-11-25 13:00:00.000000', '2026-11-26 04:30:00.000000', 'Volunteers walked the family to the Galle school shelter.', 'COMPLETED', @t5, @v3),
(@m4, '2026-11-28 15:30:00.000000', '2026-11-28 16:10:00.000000', 'Police patrol is en route to the damaged roof on Trinco Road.', 'IN_PROGRESS', @t4, @v4),
(@m5, '2026-11-24 09:40:00.000000', '2026-11-24 12:00:00.000000', 'Fire unit cleared Prince Street. No further rescue is required.', 'COMPLETED', @t2, @v5);

INSERT INTO resource_reservation (id, created_at, updated_at, quantity, status, inventory_id, victim_request_id) VALUES
(@rv1, '2026-11-26 07:20:00.000000', '2026-11-26 09:00:00.000000', 40, 'ALLOCATED', @i1, @v1),
(@rv2, '2026-11-27 03:30:00.000000', '2026-11-27 06:00:00.000000', 25, 'ALLOCATED', @i2, @v2),
(@rv3, '2026-11-25 13:20:00.000000', '2026-11-26 05:00:00.000000', 30, 'ALLOCATED', @i3, @v3),
(@rv4, '2026-11-28 15:40:00.000000', '2026-11-28 16:30:00.000000', 15, 'ALLOCATED', @i4, @v4),
(@rv5, '2026-11-24 10:00:00.000000', '2026-11-24 11:30:00.000000', 10, 'CANCELLED', @i5, @v5);

INSERT INTO resource_movement (id, created_at, updated_at, movement_type, quantity, quantity_available_after, quantity_reserved_after, inventory_id, victim_request_id, reservation_id, actor_id, reason, transfer_id) VALUES
(@mv1, '2026-11-21 02:00:00.000000', '2026-11-21 02:00:00.000000', 'RECEIPT', 420, 420, 0, @i1, NULL, NULL, @u1, 'Opening count of rice bags at the Kolonnawa district store.', NULL),
(@mv2, '2026-11-21 02:05:00.000000', '2026-11-21 02:05:00.000000', 'RECEIPT', 760, 760, 0, @i2, NULL, NULL, @u1, 'Opening count of drinking-water bottles at the Galle store.', NULL),
(@mv3, '2026-11-21 02:10:00.000000', '2026-11-21 02:10:00.000000', 'RECEIPT', 250, 250, 0, @i3, NULL, NULL, @u2, 'Opening count of blankets at the Ratnapura store.', NULL),
(@mv4, '2026-11-21 02:15:00.000000', '2026-11-21 02:15:00.000000', 'RECEIPT', 90, 90, 0, @i4, NULL, NULL, @u2, 'Opening count of first aid kits at the Batticaloa store.', NULL),
(@mv5, '2026-11-21 02:20:00.000000', '2026-11-21 02:20:00.000000', 'RECEIPT', 70, 70, 0, @i5, NULL, NULL, @u3, 'Opening count of tarpaulins at the Pettah store.', NULL);

INSERT INTO rescue_mission_reservation (rescue_mission_id, reservation_id) VALUES
(@m1, @rv1),
(@m2, @rv2),
(@m3, @rv3),
(@m4, @rv4),
(@m5, @rv5);

INSERT INTO rescue_update (id, created_at, updated_at, message, rescue_mission_id) VALUES
(@ru1, '2026-11-26 07:40:00.000000', '2026-11-26 07:40:00.000000', 'Navy boat is staged at the Kolonnawa bridge. The crew is waiting for the current to drop.', @m1),
(@ru2, '2026-11-27 04:15:00.000000', '2026-11-27 04:15:00.000000', 'Red Cross reached the blocked lane. The injured child is on a stretcher.', @m2),
(@ru3, '2026-11-26 04:35:00.000000', '2026-11-26 04:35:00.000000', 'Galle family checked in at the school shelter. Mission closed.', @m3),
(@ru4, '2026-11-28 16:15:00.000000', '2026-11-28 16:15:00.000000', 'Police patrol left the station toward Trinco Road with a first aid kit.', @m4),
(@ru5, '2026-11-24 11:50:00.000000', '2026-11-24 11:50:00.000000', 'Fire unit reported the Prince Street building clear. No one remains inside.', @m5);

INSERT INTO aid_package (id, created_at, updated_at, description, name, aid_package_type) VALUES
(@k1, '2026-11-21 03:00:00.000000', '2026-11-21 03:00:00.000000', 'Rice and dry rations for a family of five for three days.', 'Family dry ration', 'FOOD'),
(@k2, '2026-11-21 03:05:00.000000', '2026-11-21 03:05:00.000000', 'Sealed drinking water for a household with no piped supply.', 'Drinking water pack', 'WATER'),
(@k3, '2026-11-21 03:10:00.000000', '2026-11-21 03:10:00.000000', 'Blankets for people sleeping in a school hall.', 'Night blanket pack', 'BLANKETS'),
(@k4, '2026-11-21 03:15:00.000000', '2026-11-21 03:15:00.000000', 'Dressings, antiseptic, and oral rehydration for a field team.', 'Field first aid pouch', 'FIRST_AID_KIT'),
(@k5, '2026-11-21 03:20:00.000000', '2026-11-21 03:20:00.000000', 'Tarpaulin and rope for a temporary roof.', 'Temporary roof kit', 'SHELTER_SUPPLIES');

INSERT INTO aid_package_item (id, created_at, updated_at, quantity, aid_package_id, resource_id) VALUES
(@pi1, '2026-11-21 03:01:00.000000', '2026-11-21 03:01:00.000000', 2, @k1, @r1),
(@pi2, '2026-11-21 03:06:00.000000', '2026-11-21 03:06:00.000000', 6, @k2, @r2),
(@pi3, '2026-11-21 03:11:00.000000', '2026-11-21 03:11:00.000000', 4, @k3, @r3),
(@pi4, '2026-11-21 03:16:00.000000', '2026-11-21 03:16:00.000000', 1, @k4, @r4),
(@pi5, '2026-11-21 03:21:00.000000', '2026-11-21 03:21:00.000000', 1, @k5, @r5);

INSERT INTO donor (id, created_at, updated_at, email, name, phone) VALUES
(@n1, '2026-11-22 02:00:00.000000', '2026-11-22 02:00:00.000000', 'relief@redcross.lk', 'Sri Lanka Red Cross Society', '0112691095'),
(@n2, '2026-11-22 02:10:00.000000', '2026-11-22 02:10:00.000000', 'relief@sarvodaya.lk', 'Sarvodaya Shramadana Society', '0112655255'),
(@n3, '2026-11-22 02:20:00.000000', '2026-11-22 02:20:00.000000', 'foundation@masholdings.lk', 'MAS Holdings Foundation', '0112635300'),
(@n4, '2026-11-22 02:30:00.000000', '2026-11-22 02:30:00.000000', 'foundation@keells.com', 'John Keells Foundation', '0112306000'),
(@n5, '2026-11-22 02:40:00.000000', '2026-11-22 02:40:00.000000', 'care@dilmah.lk', 'Dilmah Conservation', '0114822000');

INSERT INTO donation (id, created_at, updated_at, type, donor_id, status) VALUES
(@o1, '2026-11-22 04:00:00.000000', '2026-11-23 04:00:00.000000', 'GOODS', @n1, 'VERIFIED'),
(@o2, '2026-11-22 05:00:00.000000', '2026-11-23 06:00:00.000000', 'GOODS', @n2, 'VERIFIED'),
(@o3, '2026-11-23 03:00:00.000000', '2026-11-23 08:00:00.000000', 'MONEY', @n3, 'VERIFIED'),
(@o4, '2026-11-24 03:00:00.000000', '2026-11-24 03:00:00.000000', 'MONEY', @n4, 'PENDING'),
(@o5, '2026-11-25 03:00:00.000000', '2026-11-25 09:00:00.000000', 'GOODS', @n5, 'REJECTED');

INSERT INTO donation_event (id, created_at, updated_at, event_type, message, donation_id) VALUES
(@oe1, '2026-11-23 04:00:00.000000', '2026-11-23 04:00:00.000000', 'VERIFIED', 'Red Cross rice donation counted at the Kolonnawa store.', @o1),
(@oe2, '2026-11-23 06:00:00.000000', '2026-11-23 06:00:00.000000', 'STOCK_RECEIVED', 'Sarvodaya water and blankets added to the Galle and Ratnapura stores.', @o2),
(@oe3, '2026-11-23 08:00:00.000000', '2026-11-23 08:00:00.000000', 'VERIFIED', 'MAS cash transfer matched the bank advice.', @o3),
(@oe4, '2026-11-24 03:00:00.000000', '2026-11-24 03:00:00.000000', 'REGISTERED', 'John Keells pledge recorded. Bank advice has not arrived.', @o4),
(@oe5, '2026-11-25 09:00:00.000000', '2026-11-25 09:00:00.000000', 'REJECTED', 'Dilmah tarpaulins were wet on arrival and could not be issued.', @o5);

INSERT INTO donation_item (id, created_at, updated_at, quantity, donation_id, resource_id, inventory_id) VALUES
(@oi1, '2026-11-23 04:10:00.000000', '2026-11-23 04:10:00.000000', 200, @o1, @r1, @i1),
(@oi2, '2026-11-23 06:10:00.000000', '2026-11-23 06:10:00.000000', 400, @o2, @r2, @i2),
(@oi3, '2026-11-23 06:20:00.000000', '2026-11-23 06:20:00.000000', 80, @o2, @r3, @i3),
(@oi4, '2026-11-23 04:20:00.000000', '2026-11-23 04:20:00.000000', 40, @o1, @r4, @i4),
(@oi5, '2026-11-25 03:20:00.000000', '2026-11-25 09:05:00.000000', 20, @o5, @r5, NULL);

INSERT INTO donation_payment (id, created_at, updated_at, amount, currency, payment_method, transaction_reference, donation_id) VALUES
(@op1, '2026-11-23 08:05:00.000000', '2026-11-23 08:05:00.000000', 250000, 'LKR', 'CARD', 'MAS-RELIEF-2026-1101', @o3),
(@op2, '2026-11-23 08:20:00.000000', '2026-11-23 08:20:00.000000', 75000, 'LKR', 'CASH', 'MAS-RELIEF-2026-1102', @o3),
(@op3, '2026-11-24 03:10:00.000000', '2026-11-24 03:10:00.000000', 500000, 'LKR', 'CARD', 'JK-FLOOD-2026-0901', @o4),
(@op4, '2026-11-24 03:25:00.000000', '2026-11-24 03:25:00.000000', 2000, 'USD', 'CARD', 'JK-FLOOD-2026-0902', @o4),
(@op5, '2026-11-23 09:00:00.000000', '2026-11-23 09:00:00.000000', 100000, 'LKR', 'CARD', 'MAS-RELIEF-2026-1103', @o3);

INSERT INTO aid_distribution (id, created_at, updated_at, package_count, victim_request_id, aid_package_id, status, household_id, person_id) VALUES
(@ad1, '2026-11-26 09:00:00.000000', '2026-11-26 11:00:00.000000', 2, @v1, @k1, 'DELIVERED', NULL, @p1),
(@ad2, '2026-11-27 06:00:00.000000', '2026-11-27 07:30:00.000000', 1, @v2, @k2, 'DISPATCHED', @h2, NULL),
(@ad3, '2026-11-26 05:00:00.000000', '2026-11-26 06:10:00.000000', 1, @v3, @k3, 'CONFIRMED', NULL, @p3),
(@ad4, '2026-11-28 16:30:00.000000', '2026-11-28 16:45:00.000000', 3, @v4, @k4, 'ALLOCATED', @h4, NULL),
(@ad5, '2026-11-24 11:30:00.000000', '2026-11-24 12:10:00.000000', 1, @v5, @k5, 'CANCELLED', NULL, @p5);

INSERT INTO distribution_event (id, created_at, updated_at, event_type, message, distribution_id, actor_id, acknowledgement, acknowledgement_reason) VALUES
(@de1, '2026-11-26 11:00:00.000000', '2026-11-26 11:00:00.000000', 'DELIVERED', 'Two family ration packs handed to Nimal Perera at the Kolonnawa boat point.', @ad1, @u1, 'RECIPIENT', 'Recipient signed the paper issue note.'),
(@de2, '2026-11-27 07:30:00.000000', '2026-11-27 07:30:00.000000', 'DISPATCHED', 'Water pack left the Galle store with the Ratnapura medical team.', @ad2, @u2, 'OFFICER_AUTHORIZED', 'Road to the house is still blocked, so the team carries the pack.'),
(@de3, '2026-11-26 06:10:00.000000', '2026-11-26 06:10:00.000000', 'CONFIRMED', 'Blanket pack confirmed for the Galle school shelter.', @ad3, @u2, 'OFFICER_AUTHORIZED', 'Shelter manager confirmed the family is checked in.'),
(@de4, '2026-11-28 16:45:00.000000', '2026-11-28 16:45:00.000000', 'ALLOCATED', 'Three first aid pouches reserved for the Batticaloa patrol.', @ad4, @u1, NULL, NULL),
(@de5, '2026-11-24 12:10:00.000000', '2026-11-24 12:10:00.000000', 'CANCELLED', 'Tarpaulin issue cancelled. The Pettah building has a temporary municipal cover.', @ad5, @u3, 'OFFICER_AUTHORIZED', 'Municipal crew already covered the roof.');

INSERT INTO distribution_line (id, created_at, updated_at, planned_quantity, delivered_quantity, returned_quantity, written_off_quantity, reason, distribution_id, reservation_id, resource_id) VALUES
(@dl1, '2026-11-26 11:00:00.000000', '2026-11-26 11:00:00.000000', 40, 40, 0, 0, 'NONE', @ad1, @rv1, @r1),
(@dl2, '2026-11-27 07:30:00.000000', '2026-11-27 07:30:00.000000', 25, 25, 0, 0, 'NONE', @ad2, @rv2, @r2),
(@dl3, '2026-11-26 06:10:00.000000', '2026-11-26 06:10:00.000000', 30, 28, 0, 2, 'DAMAGED', @ad3, @rv3, @r3),
(@dl4, '2026-11-28 16:45:00.000000', '2026-11-28 16:45:00.000000', 15, 15, 0, 0, 'NONE', @ad4, @rv4, @r4),
(@dl5, '2026-11-24 12:10:00.000000', '2026-11-24 12:10:00.000000', 10, 0, 10, 0, 'SHORTAGE', @ad5, @rv5, @r5);

INSERT INTO aid_distribution_reservation (distribution_id, reservation_id) VALUES
(@ad1, @rv1),
(@ad2, @rv2),
(@ad3, @rv3),
(@ad4, @rv4),
(@ad5, @rv5);

INSERT INTO alert (id, created_at, updated_at, active, message, severity, title, disaster_event_id) VALUES
(@a1, '2026-11-26 06:05:00.000000', '2026-11-26 06:05:00.000000', 1, 'Move to an upper floor. Do not walk through flowing water in Kolonnawa.', 'CRITICAL', 'Kolonnawa flood warning', @d1),
(@a2, '2026-11-27 02:20:00.000000', '2026-11-27 02:20:00.000000', 1, 'Stay off Hospital Road. Further slope movement is possible after rain.', 'HIGH', 'Ratnapura landslide warning', @d2),
(@a3, '2026-11-29 09:40:00.000000', '2026-11-29 09:40:00.000000', 1, 'Water is receding in Galle. Avoid damaged wells until they are tested.', 'MEDIUM', 'Galle flood contained', @d3),
(@a4, '2026-11-28 14:20:00.000000', '2026-11-28 14:20:00.000000', 1, 'Stay indoors along the Batticaloa coast until the wind drops.', 'HIGH', 'Batticaloa storm warning', @d4),
(@a5, '2026-11-24 12:30:00.000000', '2026-11-24 12:30:00.000000', 0, 'Prince Street is open to pedestrians. The damaged shop remains closed.', 'LOW', 'Pettah fire cleared', @d5);

INSERT INTO damage_report (id, created_at, updated_at, affected_facilities, damage_type, description, estimated_cost, disaster_event_id) VALUES
(@dm1, '2026-11-26 10:00:00.000000', '2026-11-26 10:00:00.000000', 'Kolonnawa housing scheme and the Megoda access lane', 'HOUSING', 'About 180 ground-floor houses have water inside. Two lanes are closed to cars.', 45000000, @d1),
(@dm2, '2026-11-27 06:30:00.000000', '2026-11-27 06:30:00.000000', 'Hospital Road retaining slope', 'ROAD', 'Mud and rock cover one lane. The hospital ambulance bay is still reachable from the upper road.', 18000000, @d2),
(@dm3, '2026-11-26 08:00:00.000000', '2026-11-26 08:00:00.000000', 'Richmond Hill community wells', 'WATER_SUPPLY', 'Three wells are contaminated. Households are using bottled water.', 6500000, @d3),
(@dm4, '2026-11-28 18:00:00.000000', '2026-11-28 18:00:00.000000', 'Trinco Road power line and tin roofs', 'ELECTRICITY', 'A fallen line cut power to 60 houses. Several roofs lost sheets.', 9200000, @d4),
(@dm5, '2026-11-24 13:00:00.000000', '2026-11-24 13:00:00.000000', 'Prince Street textile shop', 'COMMERCIAL', 'The ground-floor shop interior is smoke damaged. The upper floor is intact.', 3800000, @d5);

INSERT INTO disaster_event_history (id, created_at, updated_at, event_type, message, disaster_event_id, actor_id) VALUES
(@dh1, '2026-11-26 06:00:00.000000', '2026-11-26 06:00:00.000000', 'ACTIVATED', 'Kolonnawa flood marked active after the river gauge crossed the danger level.', @d1, @u1),
(@dh2, '2026-11-27 02:15:00.000000', '2026-11-27 02:15:00.000000', 'REGISTERED', 'Ratnapura landslide registered from the Hospital Road report.', @d2, @u1),
(@dh3, '2026-11-29 09:30:00.000000', '2026-11-29 09:30:00.000000', 'CONTAINED', 'Galle flood marked contained. Standing water remains in low gardens.', @d3, @u2),
(@dh4, '2026-11-28 14:10:00.000000', '2026-11-28 14:10:00.000000', 'ACTIVATED', 'Batticaloa storm marked active.', @d4, @u2),
(@dh5, '2026-11-24 12:20:00.000000', '2026-11-24 12:20:00.000000', 'RESOLVED', 'Pettah fire marked resolved after the fire unit stood down.', @d5, @u3);

INSERT INTO disaster_residency (id, created_at, updated_at, residency, context, person_id, disaster_event_id) VALUES
(@dr1, '2026-11-26 06:40:00.000000', '2026-11-26 06:40:00.000000', 'RESIDENT', 'PERMANENT', @p1, @d1),
(@dr2, '2026-11-27 02:55:00.000000', '2026-11-27 02:55:00.000000', 'RESIDENT', 'PERMANENT', @p2, @d2),
(@dr3, '2026-11-25 12:40:00.000000', '2026-11-25 12:40:00.000000', 'RESIDENT', 'PERMANENT', @p3, @d3),
(@dr4, '2026-11-28 15:20:00.000000', '2026-11-28 15:20:00.000000', 'RESIDENT', 'TEMPORARY_WORKER', @p4, @d4),
(@dr5, '2026-11-24 09:25:00.000000', '2026-11-24 09:25:00.000000', 'NON_RESIDENT', 'VISITING', @p5, @d5);

INSERT INTO residency_event (id, created_at, updated_at, previous_residency, new_residency, previous_context, new_context, person_id, disaster_event_id, actor_id) VALUES
(@re1, '2026-11-26 06:40:00.000000', '2026-11-26 06:40:00.000000', NULL, 'RESIDENT', NULL, 'PERMANENT', @p1, @d1, @u1),
(@re2, '2026-11-27 02:55:00.000000', '2026-11-27 02:55:00.000000', 'UNKNOWN', 'RESIDENT', NULL, 'PERMANENT', @p2, @d2, @u1),
(@re3, '2026-11-25 12:40:00.000000', '2026-11-25 12:40:00.000000', NULL, 'RESIDENT', NULL, 'PERMANENT', @p3, @d3, @u2),
(@re4, '2026-11-28 15:20:00.000000', '2026-11-28 15:20:00.000000', 'UNKNOWN', 'RESIDENT', 'VISITING', 'TEMPORARY_WORKER', @p4, @d4, @u2),
(@re5, '2026-11-24 09:25:00.000000', '2026-11-24 09:25:00.000000', NULL, 'NON_RESIDENT', NULL, 'VISITING', @p5, @d5, @u3);

INSERT INTO shelter (id, created_at, updated_at, capacity, contact_number, current_occupancy, name, location_id, status, facilities) VALUES
(@s1, '2026-11-26 08:00:00.000000', '2026-11-26 12:00:00.000000', 250, '0112573481', 6, 'Kolonnawa Maha Vidyalaya hall', @g1, 'OPEN', 'Drinking water, toilets, first aid corner'),
(@s2, '2026-11-27 04:00:00.000000', '2026-11-27 06:30:00.000000', 180, '0452223482', 4, 'Ratnapura St. Luke school hall', @g2, 'OPEN', 'Mats, drinking water, volunteer kitchen'),
(@s3, '2026-11-25 14:00:00.000000', '2026-11-26 05:00:00.000000', 120, '0912233483', 3, 'Galle Richmond school shelter', @g3, 'OPEN', 'Separate room for families, water tanks'),
(@s4, '2026-11-28 16:00:00.000000', '2026-11-28 17:00:00.000000', 90, '0652223484', 2, 'Batticaloa Wesley school hall', @g4, 'OPEN', 'Generator, drinking water'),
(@s5, '2026-11-24 10:00:00.000000', '2026-11-24 16:00:00.000000', 80, '0112323485', 0, 'Pettah community centre', @g5, 'CLOSED', 'Closed after the fire response ended');

INSERT INTO shelter_event (id, created_at, updated_at, event_type, message, shelter_id, actor_id) VALUES
(@se1, '2026-11-26 08:00:00.000000', '2026-11-26 08:00:00.000000', 'OPENED', 'Kolonnawa school hall opened for flood-affected families.', @s1, @u1),
(@se2, '2026-11-27 04:00:00.000000', '2026-11-27 04:00:00.000000', 'OPENED', 'Ratnapura school hall opened after the slope failure.', @s2, @u1),
(@se3, '2026-11-25 14:00:00.000000', '2026-11-25 14:00:00.000000', 'OPENED', 'Galle school shelter opened for the night.', @s3, @u2),
(@se4, '2026-11-28 16:00:00.000000', '2026-11-28 16:00:00.000000', 'OPENED', 'Batticaloa school hall opened for the storm.', @s4, @u2),
(@se5, '2026-11-24 16:00:00.000000', '2026-11-24 16:00:00.000000', 'CLOSED', 'Pettah community centre closed after residents left.', @s5, @u3);

INSERT INTO shelter_resident (id, created_at, updated_at, check_in_time, name, shelter_id, people_count, status, check_out_time, victim_request_id) VALUES
(@sr1, '2026-11-26 12:10:00.000000', '2026-11-26 12:10:00.000000', '2026-11-26 12:10:00.000000', 'Nimal Perera household', @s1, 6, 'CHECKED_IN', NULL, @v1),
(@sr2, '2026-11-27 06:40:00.000000', '2026-11-27 06:40:00.000000', '2026-11-27 06:40:00.000000', 'Fathima Rizwana household', @s2, 4, 'CHECKED_IN', NULL, @v2),
(@sr3, '2026-11-26 05:20:00.000000', '2026-11-26 05:20:00.000000', '2026-11-26 05:20:00.000000', 'Kumari Jayasinghe household', @s3, 3, 'CHECKED_IN', NULL, @v3),
(@sr4, '2026-11-28 17:10:00.000000', '2026-11-28 17:10:00.000000', '2026-11-28 17:10:00.000000', 'Suresh Anton household', @s4, 2, 'CHECKED_IN', NULL, @v4),
(@sr5, '2026-11-24 10:30:00.000000', '2026-11-24 16:00:00.000000', '2026-11-24 10:30:00.000000', 'Sanduni Fernando', @s5, 1, 'CHECKED_OUT', '2026-11-24 16:00:00.000000', @v5);

INSERT INTO shelter_resident_event (id, created_at, updated_at, event_type, message, shelter_resident_id, shelter_id, actor_id) VALUES
(@sre1, '2026-11-26 12:10:00.000000', '2026-11-26 12:10:00.000000', 'CHECKED_IN', 'Perera household checked in at Kolonnawa Maha Vidyalaya.', @sr1, @s1, @u1),
(@sre2, '2026-11-27 06:40:00.000000', '2026-11-27 06:40:00.000000', 'CHECKED_IN', 'Rizwana household checked in at Ratnapura St. Luke.', @sr2, @s2, @u1),
(@sre3, '2026-11-26 05:20:00.000000', '2026-11-26 05:20:00.000000', 'CHECKED_IN', 'Jayasinghe household checked in at the Galle school.', @sr3, @s3, @u2),
(@sre4, '2026-11-28 17:10:00.000000', '2026-11-28 17:10:00.000000', 'CHECKED_IN', 'Anton household checked in at Batticaloa Wesley.', @sr4, @s4, @u2),
(@sre5, '2026-11-24 16:00:00.000000', '2026-11-24 16:00:00.000000', 'CHECKED_OUT', 'Sanduni Fernando left the Pettah centre after the fire was cleared.', @sr5, @s5, @u3);

INSERT INTO verification_event (id, created_at, updated_at, previous_status, new_status, note, person_id, household_id, actor_id) VALUES
(@ve1, '2026-11-26 08:30:00.000000', '2026-11-26 08:30:00.000000', 'UNVERIFIED', 'VERIFIED', 'National identity card checked against the Kolonnawa household list.', @p1, NULL, @u1),
(@ve2, '2026-11-27 05:00:00.000000', '2026-11-27 05:00:00.000000', 'UNVERIFIED', 'UNDER_VERIFICATION', 'Ratnapura hospital admission slip is with the family. Card photo is pending.', @p2, NULL, @u1),
(@ve3, '2026-11-25 15:00:00.000000', '2026-11-25 15:00:00.000000', 'UNVERIFIED', 'VERIFIED', 'Galle grama niladhari confirmed the household.', NULL, @h3, @u2),
(@ve4, '2026-11-28 17:30:00.000000', '2026-11-28 17:30:00.000000', 'UNVERIFIED', 'DETAILS_PENDING', 'Batticaloa identity card was left in the damaged house.', @p4, NULL, @u2),
(@ve5, '2026-11-24 14:00:00.000000', '2026-11-24 14:00:00.000000', 'UNDER_VERIFICATION', 'NEEDS_CORRECTION', 'Pettah record used the shop name instead of the person name.', NULL, @h5, @u3);

INSERT INTO weather_data (id, created_at, updated_at, humidity, rainfall, recorded_at, temperature, wind_speed, location_id) VALUES
(@w1, '2026-11-26 05:00:00.000000', '2026-11-26 05:00:00.000000', 94.0, 86.4, '2026-11-26 05:00:00.000000', 26.2, 18.0, @g1),
(@w2, '2026-11-27 01:00:00.000000', '2026-11-27 01:00:00.000000', 96.0, 112.5, '2026-11-27 01:00:00.000000', 23.4, 12.0, @g2),
(@w3, '2026-11-25 09:00:00.000000', '2026-11-25 09:00:00.000000', 91.0, 64.0, '2026-11-25 09:00:00.000000', 27.1, 22.0, @g3),
(@w4, '2026-11-28 13:00:00.000000', '2026-11-28 13:00:00.000000', 88.0, 38.6, '2026-11-28 13:00:00.000000', 28.4, 54.0, @g4),
(@w5, '2026-11-24 08:00:00.000000', '2026-11-24 08:00:00.000000', 74.0, 0.0, '2026-11-24 08:00:00.000000', 30.2, 14.0, @g5);

INSERT INTO zone_risk_event (id, created_at, updated_at, previous_level, new_level, calculated_score, override_score, source, reason, disaster_zone_id, actor_id) VALUES
(@zr1, '2026-11-26 06:45:00.000000', '2026-11-26 06:45:00.000000', 'UNASSESSED', 'CRITICAL', 91.5, NULL, 'CALCULATED', 'High population and rising water in Kolonnawa.', @z1, @u1),
(@zr2, '2026-11-27 03:10:00.000000', '2026-11-27 03:10:00.000000', 'UNASSESSED', 'HIGH', 84.0, NULL, 'CALCULATED', 'Blocked hospital access and an injured child.', @z2, @u1),
(@zr3, '2026-11-29 09:45:00.000000', '2026-11-29 09:45:00.000000', 'HIGH', 'MEDIUM', 58.0, 58.0, 'MANUAL', 'Officer lowered the Galle zone after the water receded.', @z3, @u2),
(@zr4, '2026-11-28 15:30:00.000000', '2026-11-28 15:30:00.000000', 'UNASSESSED', 'HIGH', 73.5, NULL, 'CALCULATED', 'Strong wind and a fallen power line on Trinco Road.', @z4, @u2),
(@zr5, '2026-11-24 12:40:00.000000', '2026-11-24 12:40:00.000000', 'MEDIUM', 'LOW', 31.0, 31.0, 'MANUAL', 'Officer lowered the Pettah zone after the fire was put out.', @z5, @u3);

INSERT INTO geo_location_event (id, created_at, updated_at, previous_latitude, previous_longitude, previous_address, previous_district, previous_province, new_latitude, new_longitude, new_address, new_district, new_province, reason, geo_location_id, actor_id) VALUES
(@ge1, '2026-11-26 06:50:00.000000', '2026-11-26 06:50:00.000000', 6.9271, 79.8612, 'Colombo city centre', 'Colombo', 'Western', 6.9284, 79.8912, 'Megoda Kolonnawa Road, Kolonnawa', 'Colombo', 'Western', 'Officer moved the pin from the city centre to the flooded lane.', @g1, @u1),
(@ge2, '2026-11-27 03:05:00.000000', '2026-11-27 03:05:00.000000', 6.6800, 80.3900, 'Ratnapura bus stand', 'Ratnapura', 'Sabaragamuwa', 6.6828, 80.3992, 'Hospital Road, Ratnapura', 'Ratnapura', 'Sabaragamuwa', 'Officer moved the pin to the failed slope.', @g2, @u1),
(@ge3, '2026-11-25 12:15:00.000000', '2026-11-25 12:15:00.000000', 6.0330, 80.2170, 'Galle fort', 'Galle', 'Southern', 6.0368, 80.2170, 'Richmond Hill Road, Galle', 'Galle', 'Southern', 'Officer moved the pin from the fort to the flooded houses.', @g3, @u2),
(@ge4, '2026-11-28 14:50:00.000000', '2026-11-28 14:50:00.000000', 7.7100, 81.6900, 'Batticaloa lagoon edge', 'Batticaloa', 'Eastern', 7.7172, 81.7001, 'Trinco Road, Batticaloa', 'Batticaloa', 'Eastern', 'Officer moved the pin to the damaged roofs.', @g4, @u2),
(@ge5, '2026-11-24 09:05:00.000000', '2026-11-24 09:05:00.000000', 6.9350, 79.8500, 'Pettah market', 'Colombo', 'Western', 6.9396, 79.8541, 'Prince Street, Pettah', 'Colombo', 'Western', 'Officer moved the pin to the burnt shop.', @g5, @u3);

COMMIT;
