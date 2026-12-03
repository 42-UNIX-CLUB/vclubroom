-- E32-S03: community moderators, appointed by admins, and content they removed.
create table community.moderators
(
    user_id      uuid primary key,
    appointed_by uuid        not null,
    appointed_at timestamptz not null
);
alter table community.posts add column hidden_at timestamptz, add column hidden_by uuid;
alter table community.room_messages add column hidden_at timestamptz, add column hidden_by uuid;
