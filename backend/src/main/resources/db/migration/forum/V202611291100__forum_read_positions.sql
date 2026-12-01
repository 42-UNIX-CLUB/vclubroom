-- forum.read_positions (E24-S02): when each person last opened each forum channel. Posts after it are unread.
create table forum.read_positions
(
    user_id    uuid        not null,
    channel_id uuid        not null,
    read_at    timestamptz not null,
    primary key (user_id, channel_id)
);
