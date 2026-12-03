-- E37-S02: an admin can prepare an account for someone who will log in with 42: their first Login with 42 with that
-- login lands in this account (and links it) instead of making a new one. welcome_pending shows them a welcome once.
alter table identity.users add column expected_ft_login varchar(64);
alter table identity.users add column welcome_pending boolean not null default false;
create unique index ux_users_expected_ft_login on identity.users (lower(expected_ft_login)) where expected_ft_login is not null;
