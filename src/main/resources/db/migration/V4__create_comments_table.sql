CREATE TABLE comments (
  id bigserial PRIMARY KEY,
  content text NOT NULL,
  post_id bigint NOT NULL REFERENCES posts(id) ON DELETE CASCADE,
  user_id bigint REFERENCES users(id) ON DELETE SET NULL
);