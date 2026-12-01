-- Stock accountability for new ledger rows.
-- Existing movements stay valid: actor, reason, and transfer id are nullable and are not backfilled.

ALTER TABLE `resource_movement`
    ADD COLUMN `actor_id` binary(16) NULL,
    ADD COLUMN `reason` varchar(500) NULL,
    ADD COLUMN `transfer_id` binary(16) NULL,
    ADD KEY `IXmovement_transfer` (`transfer_id`),
    ADD CONSTRAINT `FKmovement_actor` FOREIGN KEY (`actor_id`) REFERENCES `users` (`id`);

ALTER TABLE `resource_movement`
    MODIFY `movement_type` enum(
        'ADJUST',
        'ALLOCATE',
        'RECEIPT',
        'RELEASE',
        'RESERVE',
        'WRITE_OFF',
        'TRANSFER_OUT',
        'TRANSFER_IN',
        'RETURN'
    ) NOT NULL;
