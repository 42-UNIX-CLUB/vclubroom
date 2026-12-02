-- E30-S01: what people do, for the feed (joins, posts, events, new clubs). Who may see an item is decided when the feed
-- is read (space access, friends, blocks, sharing), never stored. Pruned after 90 days.
create table social.activities
(
    id        uuid primary key,
    kind      varchar(16)  not null check (kind in ('JOINED_CLUB', 'POSTED', 'SCHEDULED_EVENT', 'NEW_CLUB')),
    actor_id  uuid         not null,
    club_id   uuid         not null,
    space_id  uuid,                                   -- POSTED, SCHEDULED_EVENT: where it is (read access is checked then)
    target_id uuid         not null,                  -- the membership, post, event or club
    title     varchar(200),
    excerpt   varchar(300),
    at        timestamptz  not null,
    unique (kind, target_id)                          -- a redelivered event records nothing new
);
create index ix_activities_at on social.activities (at desc);
create index ix_activities_club on social.activities (club_id, at desc);
create index ix_activities_actor on social.activities (actor_id, at desc);

-- Whether my friends see my activity (owner's decision: on by default).
create table social.settings
(
    user_id        uuid primary key,
    share_activity boolean not null default true
);
