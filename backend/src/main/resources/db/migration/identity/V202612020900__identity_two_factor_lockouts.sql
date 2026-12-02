-- #376: each time an account's code checks lock (5 wrong codes), so admins hear of repeated lockouts.
create table identity.two_factor_lockouts
(
    user_id   uuid        not null references identity.users (id) on delete cascade,
    locked_at timestamptz not null
);
create index ix_two_factor_lockouts_user on identity.two_factor_lockouts (user_id, locked_at desc);
