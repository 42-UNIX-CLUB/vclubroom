-- E38-S01: replies and reactions in direct and group conversations, as elsewhere in the app.
alter table conversation.messages add column reply_to_id bigint references conversation.messages (id) on delete set null;

create table conversation.reactions
(
    message_id bigint      not null references conversation.messages (id) on delete cascade,
    user_id    uuid        not null,
    emoji      varchar(32) not null,
    created_at timestamptz not null,
    primary key (message_id, user_id, emoji)
);
