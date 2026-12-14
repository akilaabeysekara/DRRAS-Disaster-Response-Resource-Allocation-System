-- A password reset link stores only the SHA-256 hash of the token.
-- The raw token is emailed once and is never written here.
-- used_at marks a single-use token. Deleting the account removes its tokens.

CREATE TABLE `password_reset_token` (
    `id` binary(16) NOT NULL,
    `created_at` datetime(6) NOT NULL,
    `updated_at` datetime(6) NOT NULL,
    `token_hash` varchar(64) NOT NULL,
    `expires_at` datetime(6) NOT NULL,
    `used_at` datetime(6) NULL,
    `user_id` binary(16) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKpassword_reset_token_hash` (`token_hash`),
    KEY `IXpassword_reset_user` (`user_id`, `used_at`),
    KEY `IXpassword_reset_expires` (`expires_at`),
    CONSTRAINT `FKpassword_reset_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
