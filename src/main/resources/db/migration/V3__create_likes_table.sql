CREATE TABLE likes (
id bigserial PRIMARY KEY,
user_id INTEGER REFERENCES users(id),
post_id INTEGER REFERENCES posts(id),
likes boolean NOT NULL



);