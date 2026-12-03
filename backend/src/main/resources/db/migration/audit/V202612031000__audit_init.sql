-- audit schema (E35-S01): what platform admins (and community moderators) did. Written in the action's transaction;
-- never changed by the app; entries older than a year are removed by a daily job.
create schema if not exists audit;

create table audit.entries
(
    id           uuid primary key,
    at           timestamptz  not null,
    actor_id     uuid         not null,
    action       varchar(48)  not null,
    target_type  varchar(24)  not null,
    target_id    varchar(64)  not null,
    target_label varchar(200),
    details      jsonb        not null default '{}'
);
create index ix_audit_at on audit.entries (at desc);
create index ix_audit_actor on audit.entries (actor_id, at desc);
create index ix_audit_action on audit.entries (action, at desc);
