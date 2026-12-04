-- E39-S02: a reaction can be a club's custom emoji, stored as ":name:" (up to 34 characters).
alter table forum.reactions alter column emoji type varchar(40);
