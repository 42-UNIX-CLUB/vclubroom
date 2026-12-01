-- membership.invite_links (E07-S05): a link that lets whoever opens it join the club, whatever its join policy, until
-- it expires (at most 30 days), is used up or is revoked. Only a hash of the token is kept: it's shown once.
create table membership.invite_links
(
    id          uuid primary key,
    club_id     uuid        not null,
    token_hash  varchar(64) not null unique,          -- SHA-256 of the token, in hex
    created_by  uuid        not null,
    created_at  timestamptz not null,
    expires_at  timestamptz not null,
    max_uses    int,                                  -- null: no limit until it expires
    uses        int         not null default 0,
    revoked_at  timestamptz
);
create index ix_invite_links_club on membership.invite_links (club_id, created_at desc);

-- Who joined through which link: the club's record of it.
create table membership.invite_link_uses
(
    link_id    uuid        not null references membership.invite_links (id) on delete cascade,
    user_id    uuid        not null,
    joined_at  timestamptz not null,
    primary key (link_id, user_id)
);
