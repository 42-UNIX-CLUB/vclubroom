-- E36-S03: an opt-in leaderboard per challenge (managers switch it on; anyone can hide), and the finished-goal message
-- in the club's chat, which managers can turn off per goal.
alter table goals.goals add column leaderboard boolean not null default false;
alter table goals.goals add column announce_finish boolean not null default true;
alter table goals.joins add column hide_from_leaderboard boolean not null default false;
