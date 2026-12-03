-- E32-S07: follow anyone, without being friends. Blocks end follows both ways and prevent new ones.
create table social.follows
(
    follower_id uuid        not null,
    followee_id uuid        not null,
    created_at  timestamptz not null,
    primary key (follower_id, followee_id),
    check (follower_id <> followee_id)
);
create index ix_follows_followee on social.follows (followee_id);
