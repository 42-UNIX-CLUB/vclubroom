-- identity.two_factor and identity.two_factor_recovery_codes (E23-S01): an authenticator app (TOTP, RFC 6238) as a
-- second factor. The secret is stored encrypted (AES-GCM, key APP_TWO_FACTOR_KEY); recovery codes only as hashes.
create table identity.two_factor
(
    user_id          uuid primary key references identity.users (id) on delete cascade,
    secret           bytea       not null,          -- 12-byte nonce, then the AES-GCM ciphertext and tag
    created_at       timestamptz not null,
    confirmed_at     timestamptz,                   -- null: set up but not confirmed with a code yet (not on)
    last_used_step   bigint      not null default 0, -- the 30-second step of the last accepted code: no replay
    failed_attempts  int         not null default 0,
    locked_until     timestamptz                    -- after 5 wrong codes in a row, no code is checked until then
);

create table identity.two_factor_recovery_codes
(
    id         uuid primary key,
    user_id    uuid        not null references identity.users (id) on delete cascade,
    code_hash  varchar(64) not null,                -- SHA-256 of the code, in hex
    created_at timestamptz not null,
    used_at    timestamptz
);
create index ix_two_factor_recovery_codes_user on identity.two_factor_recovery_codes (user_id) where used_at is null;
