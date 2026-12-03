-- E36-S03: system rows in a thread (a goal's milestone markers). The author is the person it is about; system_kind says
-- how to show it, and such rows can't be edited, replied to or reported.
alter table forum.comments add column system_kind varchar(24);
