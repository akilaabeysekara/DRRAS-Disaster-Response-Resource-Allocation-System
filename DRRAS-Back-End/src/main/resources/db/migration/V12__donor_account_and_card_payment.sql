-- A public account registers once as a donor. Card charges keep the brand and last four digits.
-- The card number and security code are not columns.

ALTER TABLE `donor`
    ADD COLUMN `user_id` binary(16) NULL,
    ADD UNIQUE KEY `UK_donor_user` (`user_id`),
    ADD CONSTRAINT `FK_donor_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

ALTER TABLE `donation_payment`
    ADD COLUMN `card_brand` varchar(20) NULL,
    ADD COLUMN `card_last4` varchar(4) NULL;
