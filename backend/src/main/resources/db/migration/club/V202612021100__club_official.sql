-- E30-S03: the community club is the platform's own, "official" club. There is at most one.
alter table club.clubs add column official boolean not null default false;
create unique index ux_clubs_one_official on club.clubs (official) where official;
