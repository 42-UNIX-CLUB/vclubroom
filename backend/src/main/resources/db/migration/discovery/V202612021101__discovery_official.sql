-- E30-S03: the official (community) club shows a badge and comes first in the directory.
alter table discovery.club_cards add column official boolean not null default false;
