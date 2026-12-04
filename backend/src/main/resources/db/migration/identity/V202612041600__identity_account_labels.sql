-- U-16 (owner, 2026-12-04): a label after people's names. Staff and Alumni come from 42; local accounts not linked to
-- 42 are Guests unless created as Partners; an admin can override any of it (NONE: no label).
alter table identity.users add column local_label varchar(16) not null default 'GUEST'
    constraint ck_users_local_label check (local_label in ('GUEST', 'PARTNER'));
alter table identity.users add column label_override varchar(16)
    constraint ck_users_label_override check (label_override in ('STAFF', 'ALUMNI', 'GUEST', 'PARTNER', 'NONE'));
