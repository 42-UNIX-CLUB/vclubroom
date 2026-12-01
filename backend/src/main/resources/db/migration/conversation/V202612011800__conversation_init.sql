-- conversation schema (E27): direct messages, one to one or in small groups. Chat's tables need a club and a space.
create schema if not exists conversation;

create table conversation.conversations
(
    id              uuid primary key,
    kind            varchar(8)  not null check (kind in ('DIRECT', 'GROUP')),
    direct_key      varchar(80) unique,               -- DIRECT only: '<smaller uuid>:<larger uuid>', one per pair
    title           varchar(80),                      -- GROUP only (E27-S03)
    created_by      uuid        not null,
    created_at      timestamptz not null,
    last_message_at timestamptz,
    check ((kind = 'DIRECT') = (direct_key is not null))
);

create table conversation.participants
(
    conversation_id      uuid        not null references conversation.conversations (id) on delete cascade,
    user_id              uuid        not null,
    joined_at            timestamptz not null,
    left_at              timestamptz,
    last_read_message_id bigint,
    primary key (conversation_id, user_id)
);
create index ix_participants_user on conversation.participants (user_id) where left_at is null;

create table conversation.messages
(
    id              bigserial primary key,
    conversation_id uuid          not null references conversation.conversations (id) on delete cascade,
    author_id       uuid          not null,
    body            varchar(4000) not null,
    created_at      timestamptz   not null,
    edited_at       timestamptz,
    deleted_at      timestamptz
);
create index ix_messages_conversation on conversation.messages (conversation_id, id desc);

-- Who may message me besides my friends (owner's decision: friends only by default).
create table conversation.settings
(
    user_id           uuid primary key,
    from_club_members boolean not null default false
);
