-- U-20 (owner, 2026-12-04): joining a club that needs approval stays out of friends' feeds unless the person opts in.
alter table social.settings add column share_closed_club_joins boolean not null default false;
-- Decided when the join happens, so turning the setting on later doesn't reveal earlier joins.
alter table social.activities add column private_join boolean not null default false;
-- Earlier joins to clubs that aren't open: private, as the default now says.
update social.activities a set private_join = true
where a.kind = 'JOINED_CLUB' and exists (select 1 from club.clubs c where c.id = a.club_id and c.join_policy <> 'OPEN');
