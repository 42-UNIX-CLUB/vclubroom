-- E32-S04: reactions with any emoji on community posts and replies.
create table community.reactions
(
    post_id    uuid        not null references community.posts (id),
    user_id    uuid        not null,
    emoji      varchar(32) not null,
    created_at timestamptz not null,
    primary key (post_id, user_id, emoji)
);
