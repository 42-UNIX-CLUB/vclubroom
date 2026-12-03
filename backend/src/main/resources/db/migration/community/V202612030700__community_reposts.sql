-- E32-S08: reposts (a post that shares another, with no text of its own) and quotes (a post that embeds another).
alter table community.posts add column repost_of uuid references community.posts (id),
                            add column quote_of  uuid references community.posts (id);
create unique index ux_community_one_repost on community.posts (author_id, repost_of)
    where repost_of is not null and deleted_at is null;
create index ix_community_reposts on community.posts (repost_of) where repost_of is not null and deleted_at is null;
