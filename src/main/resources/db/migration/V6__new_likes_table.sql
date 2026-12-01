DROP TABLE IF EXISTS likes;
CREATE TABLE likes (
id bigserial PRIMARY KEY,
user_id INTEGER NOT NULL REFERENCES users(id),
post_id INTEGER NOT NULL REFERENCES posts(id),
UNIQUE (user_id, post_id)
);