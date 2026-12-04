-- E37-S01: the 42 link belongs to the account, whatever created it. ft_login is the linked 42 login (until now the
-- account's own login for 42 accounts); an account is linked when ft_id is set.
alter table identity.users add column ft_login varchar(64);
update identity.users set ft_login = login where ft_id is not null;

-- A 42 account may now have a password, and a local one a 42 link. What stays true: every account has a way in.
alter table identity.users drop constraint ck_users_provider_fields;
alter table identity.users add constraint ck_users_sign_in_method check (ft_id is not null or password_hash is not null);
