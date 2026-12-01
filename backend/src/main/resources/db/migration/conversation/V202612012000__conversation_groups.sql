-- E27-S03: group conversations show who joined, left, was removed, or renamed it, as system lines.
alter table conversation.messages add column system boolean not null default false;
