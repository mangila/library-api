CREATE TABLE account
(
    id uuid,
    username text UNIQUE NOT NULL,
    password text NOT NULL,
    active boolean NOT NULL,
    roles jsonb NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    updated_at timestamp(6) with time zone NOT NULL,
    version bigint NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE account_refresh_token
(
    id uuid,
    account_id uuid,
    token text UNIQUE,
    expires_at timestamp(6) with time zone NOT NULL,
    user_agent text NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE account_setting
(
    account_id uuid,
    settings jsonb NOT NULL,
    PRIMARY KEY (account_id)
);
