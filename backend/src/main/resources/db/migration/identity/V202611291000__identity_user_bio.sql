-- identity.users.bio (E24-S01): a few lines people write about themselves for their profile page. Plain text.
alter table identity.users add column bio varchar(500);
