-- E32-S09: the community post someone pins to their profile (one).
create table community.pinned_posts
(
    user_id uuid primary key,
    post_id uuid not null references community.posts (id)
);
