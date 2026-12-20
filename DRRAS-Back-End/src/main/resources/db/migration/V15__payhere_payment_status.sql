-- PayHere checkout state. Existing cash and manual card rows stay recorded payments.
-- The gateway payment id is unique when PayHere sends one. Nulls stay allowed.

ALTER TABLE `donation_payment`
    ADD COLUMN `payment_status` varchar(20) NOT NULL DEFAULT 'RECORDED',
    ADD COLUMN `gateway_payment_id` varchar(100) NULL,
    ADD COLUMN `gateway_status_code` varchar(8) NULL,
    ADD UNIQUE KEY `UK_donation_payment_gateway` (`gateway_payment_id`);
