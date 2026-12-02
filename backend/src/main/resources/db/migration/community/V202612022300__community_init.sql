-- community schema (E32-S01): the open Community tab. Topics, managed by admins, and Threads-style posts: short text,
-- up to 4 images, replies threaded below their root post. Blocks are applied when reading.
create schema if not exists community;

create table community.topics
(
    id          uuid primary key,
    slug        varchar(40)  not null unique,
    name        varchar(40)  not null,
    description varchar(200),
    position    int          not null default 0,
    archived_at timestamptz,
    created_at  timestamptz  not null
);

insert into community.topics (id, slug, name, description, position, created_at) values
    (gen_random_uuid(), 'general', 'General', 'Talk about anything with everyone', 0, now()),
    (gen_random_uuid(), 'introductions', 'Introductions', 'New here? Say hello', 1, now()),
    (gen_random_uuid(), 'help', 'Help', 'Questions about Virtual Clubroom, 42 and campus life', 2, now()),
    (gen_random_uuid(), 'projects', 'Projects', 'Show what you are building', 3, now());

create table community.posts
(
    id          uuid primary key,
    topic_id    uuid          not null references community.topics (id),
    author_id   uuid          not null,
    body        varchar(500)  not null,
    media_ids   uuid[]        not null default '{}',
    root_id     uuid references community.posts (id),     -- null: a post; set: a reply in that post's thread
    reply_to_id uuid references community.posts (id),     -- the post or reply it answers
    reply_count int           not null default 0,         -- on root posts: replies in the thread
    created_at  timestamptz   not null,
    deleted_at  timestamptz
);
create index ix_community_posts_topic on community.posts (topic_id, created_at desc) where root_id is null;
create index ix_community_posts_all on community.posts (created_at desc) where root_id is null;
create index ix_community_posts_thread on community.posts (root_id, created_at);
