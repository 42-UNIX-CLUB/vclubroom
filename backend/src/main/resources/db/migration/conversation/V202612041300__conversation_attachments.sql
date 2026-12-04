-- E38-S02: pictures and files in conversations, with the club chat's upload (same limits and kinds).
alter table conversation.messages add column media_ids uuid[] not null default '{}';
