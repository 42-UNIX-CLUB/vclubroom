-- E36-S03: who finished which goal (once, even after an undo and a redo), milestone markers already posted, and badges
-- per club. "Show my badges on my profile" is on unless a row here says otherwise.
create table goals.finishes
(
    goal_id     uuid        not null references goals.goals (id) on delete cascade,
    user_id     uuid        not null,
    finished_at timestamptz not null,
    primary key (goal_id, user_id)
);
create index ix_finishes_user on goals.finishes (user_id);

create table goals.milestone_marks
(
    item_id uuid        not null references goals.items (id) on delete cascade,
    user_id uuid        not null,
    at      timestamptz not null,
    primary key (item_id, user_id)
);

create table goals.badges
(
    user_id   uuid        not null,
    club_id   uuid        not null,
    kind      varchar(16) not null check (kind in ('FIRST_FINISH', 'FINISHER', 'EARLY_BIRD', 'STREAK_7', 'STREAK_30', 'STREAK_100')),
    earned_at timestamptz not null,
    goal_id   uuid,                                  -- the goal that earned it, for its words ("Finished Read Dune 3 days early")
    primary key (user_id, club_id, kind)
);

create table goals.badge_settings
(
    user_id uuid primary key,
    shown   boolean not null
);
