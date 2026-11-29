-- report schema (E25-S02): reports about content or people, routed to a club's moderators (content in a club) or to
-- platform admins (people). The reporter is never shown to the reported person.
create schema if not exists report;

create table report.reports
(
    id          uuid primary key,
    reporter_id uuid         not null,
    target_type varchar(16)  not null check (target_type in ('POST', 'COMMENT', 'MESSAGE', 'USER')),
    target_id   varchar(40)  not null,                -- a uuid, or a chat message's number
    club_id     uuid,                                 -- null: for platform admins
    target_author_id uuid    not null,
    reason      varchar(16)  not null check (reason in ('SPAM', 'HARASSMENT', 'INAPPROPRIATE', 'OTHER')),
    details     varchar(1000),
    status      varchar(16)  not null default 'OPEN' check (status in ('OPEN', 'DISMISSED', 'ACTIONED')),
    decided_by  uuid,
    decided_at  timestamptz,
    created_at  timestamptz  not null,
    unique (reporter_id, target_type, target_id)
);
create index ix_reports_club_open on report.reports (club_id, created_at desc) where status = 'OPEN';
