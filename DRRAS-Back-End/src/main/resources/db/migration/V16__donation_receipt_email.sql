-- Record whether a verified PayHere receipt was attempted. Existing payment rows stay unchanged.
-- A repeated notification reads this status and does not send another receipt.

ALTER TABLE `donation_payment`
    ADD COLUMN `receipt_email_status` varchar(20) NULL,
    ADD COLUMN `receipt_email_sent_at` datetime(6) NULL;
