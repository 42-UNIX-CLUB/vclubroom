-- identity.blocks (E25-S01): one-way, silent blocks. The blocker no longer sees the other person's content (collapsed
-- in the app), and later direct messages and friend requests refuse them.
create table identity.blocks
(
    blocker_id uuid        not null references identity.users (id) on delete cascade,
    blocked_id uuid        not null references identity.users (id) on delete cascade,
    created_at timestamptz not null,
    primary key (blocker_id, blocked_id),
    check (blocker_id <> blocked_id)
);
