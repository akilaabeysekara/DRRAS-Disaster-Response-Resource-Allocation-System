-- Issued JWTs carry this version. Logout and a password change increment it, which rejects older tokens.

ALTER TABLE users
    ADD COLUMN token_version INT NOT NULL DEFAULT 0;
