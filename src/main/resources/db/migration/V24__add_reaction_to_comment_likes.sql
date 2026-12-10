-- every comment like now says which reaction it is; existing likes become hearts
ALTER TABLE comment_likes
    ADD COLUMN reaction VARCHAR(20) NOT NULL DEFAULT 'HEART';