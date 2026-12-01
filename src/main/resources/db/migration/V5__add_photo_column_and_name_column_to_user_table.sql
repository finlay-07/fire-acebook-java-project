ALTER TABLE users
    ADD COLUMN name VARCHAR(255),
    ADD COLUMN avatar_url VARCHAR(255) DEFAULT '/images/default-avatar.png';