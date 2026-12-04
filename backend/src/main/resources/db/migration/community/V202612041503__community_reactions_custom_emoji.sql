-- E39-S02: a reaction can be one of the Community's custom emoji, stored as ":name:" (up to 34 characters).
alter table community.reactions alter column emoji type varchar(40);
