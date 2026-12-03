-- E04-S05: a club's address can change; every old slug stays here so old links keep working (they redirect).
create table club.slug_aliases
(
    slug       varchar(40) primary key,
    club_id    uuid        not null references club.clubs (id),
    created_at timestamptz not null
);
create index ix_slug_aliases_club on club.slug_aliases (club_id);
