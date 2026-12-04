-- E37-S03: "Forgot password?" links. Only the token's SHA-256 is kept; a link works once, for 30 minutes.
create table identity.password_resets
(
    token_hash varchar(64) primary key,
    user_id    uuid        not null references identity.users (id) on delete cascade,
    created_at timestamptz not null,
    expires_at timestamptz not null,
    used_at    timestamptz
);
create index ix_password_resets_user on identity.password_resets (user_id, created_at desc);
