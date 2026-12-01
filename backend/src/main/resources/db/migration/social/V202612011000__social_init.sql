-- social schema (E26-S01): friend requests and friendships.
create schema if not exists social;

-- One request per pair and direction. A declined one stays, so its sender keeps seeing it as waiting (silent decline).
create table social.friend_requests
(
    id           uuid primary key,
    sender_id    uuid        not null,
    recipient_id uuid        not null,
    created_at   timestamptz not null,
    declined_at  timestamptz,
    cancelled_at timestamptz,                         -- a declined request its sender withdrew: kept, so asking again stays declined
    unique (sender_id, recipient_id),
    check (sender_id <> recipient_id)
);
create index ix_friend_requests_recipient on social.friend_requests (recipient_id, created_at desc) where declined_at is null;

-- One row per friendship, the smaller id first.
create table social.friendships
(
    user_a uuid        not null,
    user_b uuid        not null,
    since  timestamptz not null,
    primary key (user_a, user_b),
    check (user_a < user_b)
);
create index ix_friendships_user_b on social.friendships (user_b);
