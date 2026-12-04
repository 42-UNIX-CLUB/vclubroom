-- E39-S01: custom emoji, per club (club_id) or the Community's (club_id null); names unique within a set.
create schema if not exists emoji;

create table emoji.emoji (
    id          uuid         primary key,
    club_id     uuid,
    name        varchar(32)  not null check (name ~ '^[a-z0-9_]{2,32}$'),
    media_id    uuid         not null,
    poster_id   uuid,
    animated    boolean      not null default false,
    created_by  uuid         not null,
    created_at  timestamptz  not null
);

create unique index emoji_name_per_set on emoji.emoji (coalesce(club_id, '00000000-0000-0000-0000-000000000000'::uuid), name);
