-- E36-S03: system rows in a chat (a finished goal). The author is the person it is about; system_kind says how to show
-- it, and such rows can't be edited or reported, and only moderators delete them.
alter table chat.messages add column system_kind varchar(24);
