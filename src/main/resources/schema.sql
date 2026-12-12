-- The single Profile, stored as one JSON document.
CREATE TABLE IF NOT EXISTS profile (
  id       INTEGER PRIMARY KEY CHECK (id = 1),
  document TEXT    NOT NULL
);
