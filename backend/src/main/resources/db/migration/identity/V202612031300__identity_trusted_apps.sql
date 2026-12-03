-- E31-S03: an admin marks a registered app as a trusted club platform: it may then ask for platform:identity.
alter table identity.oauth_apps add column trusted boolean not null default false;
