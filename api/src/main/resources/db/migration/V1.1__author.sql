CREATE TABLE author
(
    id uuid NOT NULL,
    open_library_key text NOT NULL,
    name text,
    personal_name text,
    birth_date text,
    death_date text,
    location text,
    wikipedia text,
    bio text,
    alternate_names jsonb,
    books jsonb,
    links jsonb,
    uris jsonb,
    works jsonb,
    open_library_json jsonb,
    created_at timestamp(6) with time zone NOT NULL,
    PRIMARY KEY (id)
);
