-- E38-S04: a group's picture and short description, set by anyone in it.
alter table conversation.conversations add column picture_id uuid;
alter table conversation.conversations add column description varchar(200);
