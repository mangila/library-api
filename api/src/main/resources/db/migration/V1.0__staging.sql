CREATE UNLOGGED TABLE staging
(
    type text NOT NULL,
    key text PRIMARY KEY,
    revision integer NOT NULL DEFAULT 0,
    last_modified text NOT NULL,
    json jsonb NOT NULL
);
