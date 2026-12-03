-- E32-S09: how a profile looks: a banner, an accent from a fixed palette, and up to 5 links ([{label, url}]).
create table social.profile_looks
(
    user_id         uuid primary key,
    banner_media_id uuid,
    accent          varchar(16),
    links           jsonb not null default '[]'
);
