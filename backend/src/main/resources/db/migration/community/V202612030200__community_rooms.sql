-- E32-S02: a live chat room per community topic. Blocks are applied when reading history; live messages carry their
-- author so each client hides people it blocked.
create table community.room_messages
(
    id         bigserial primary key,
    topic_id   uuid          not null references community.topics (id),
    author_id  uuid          not null,
    body       varchar(1000) not null,
    created_at timestamptz   not null,
    deleted_at timestamptz
);
create index ix_room_messages_topic on community.room_messages (topic_id, id desc);
