-- goals schema (E36-S01): club goals made of items (milestones with due dates, or checklist entries). Personal goals:
-- members join, then tick items for themselves. Shared goals: one status per item.
create schema if not exists goals;

create table goals.goals
(
    id             uuid primary key,
    club_id        uuid         not null,
    title          varchar(120) not null,
    description    varchar(1000),
    kind           varchar(16)  not null check (kind in ('MILESTONES', 'CHECKLIST')),
    progress       varchar(16)  not null check (progress in ('PERSONAL', 'SHARED')),
    thread_post_id uuid,                      -- the forum post where the goal is discussed
    featured       boolean      not null default false,
    created_by     uuid         not null,
    created_at     timestamptz  not null,
    archived_at    timestamptz
);
create index ix_goals_club on goals.goals (club_id, created_at desc);
create unique index ux_goals_one_featured on goals.goals (club_id) where featured and archived_at is null;

create table goals.items
(
    id       uuid primary key,
    goal_id  uuid         not null references goals.goals (id) on delete cascade,
    title    varchar(160) not null,
    due_on   date,
    position int          not null,
    done_at  timestamptz,                     -- shared goals
    done_by  uuid
);
create index ix_goal_items on goals.items (goal_id, position);

create table goals.joins
(
    goal_id   uuid        not null references goals.goals (id) on delete cascade,
    user_id   uuid        not null,
    joined_at timestamptz not null,
    primary key (goal_id, user_id)
);

create table goals.progress
(
    item_id uuid        not null references goals.items (id) on delete cascade,
    user_id uuid        not null,
    done_at timestamptz not null,
    primary key (item_id, user_id)
);
