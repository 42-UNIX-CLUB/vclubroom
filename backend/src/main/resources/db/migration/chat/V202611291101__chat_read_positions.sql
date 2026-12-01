-- chat.read_positions (E24-S02): the last message each person has seen in each chat channel. Later ones are unread.
create table chat.read_positions
(
    user_id              uuid   not null,
    channel_id           uuid   not null,
    last_read_message_id bigint not null,
    primary key (user_id, channel_id)
);
