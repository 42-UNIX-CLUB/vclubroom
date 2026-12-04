-- U-15 / E37-S05 (owner, 2026-12-04): a Clubroom name (handle) apart from the 42 login, and whether 42 logins show.
alter table identity.users add column handle varchar(64);   -- as wide as login: the backfill copies it; chosen names are 3-30
update identity.users set handle = lower(login);
alter table identity.users alter column handle set not null;
create unique index ux_users_handle on identity.users (lower(handle));
alter table identity.users add column handle_changed_at timestamptz;          -- 30-day cooldown; null: never changed
alter table identity.users add column handle_auto boolean not null default false;   -- made from the display name
alter table identity.users add column ft_login_override varchar(8)
    constraint ck_users_ft_login_override check (ft_login_override in ('SHOWN', 'HIDDEN'));   -- an admin's choice
alter table identity.users add column show_ft_login boolean not null default false;        -- the person's, while hidden

-- A changed handle stays reserved for its former owner for 30 days, then frees up (no redirects).
create table identity.retired_handles (
    handle     varchar(64) primary key,
    user_id    uuid        not null references identity.users (id) on delete cascade,
    until      timestamptz not null
);

create table identity.platform_settings (
    key        varchar(64) primary key,
    value      varchar(64) not null,
    updated_at timestamptz not null default now()
);
insert into identity.platform_settings (key, value) values ('ft_logins_on_profiles', 'SHOWN');
