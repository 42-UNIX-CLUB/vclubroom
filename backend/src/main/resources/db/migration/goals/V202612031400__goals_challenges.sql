-- E36-S02: recurring challenges (daily or weekly check-ins, kind streaks) and reminders sent once per item and person.
alter table goals.goals drop constraint goals_kind_check;
alter table goals.goals add constraint goals_kind_check check (kind in ('MILESTONES', 'CHECKLIST', 'CHALLENGE'));
alter table goals.goals add column cadence varchar(8) check (cadence in ('DAILY', 'WEEKLY'));

-- One per person and period: the club day (daily) or the Monday that starts the club week (weekly).
create table goals.checkins
(
    goal_id uuid        not null references goals.goals (id) on delete cascade,
    user_id uuid        not null,
    period  date        not null,
    at      timestamptz not null,
    primary key (goal_id, user_id, period)
);
