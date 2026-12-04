-- E37-S06: an admin restores someone's access after checking it's them: a one-time sign-in link (the same table as
-- reset links, purpose SIGN_IN), or a temporary password that must be changed right after logging in.
alter table identity.password_resets add column purpose varchar(16) not null default 'RESET' check (purpose in ('RESET', 'SIGN_IN'));
alter table identity.users add column password_must_change boolean not null default false;
