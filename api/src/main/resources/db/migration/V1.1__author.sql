CREATE TABLE author
(
    id uuid NOT NULL,
    open_library_key text NOT NULL,
    books jsonb,
    works jsonb,
    open_library_json jsonb,
    created_at timestamp(6) with time zone NOT NULL,
    PRIMARY KEY (id)
);
