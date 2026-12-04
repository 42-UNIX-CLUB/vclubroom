-- E37-S06: "I can't log in" tickets come from people who can't sign in: no account to attach, a contact email instead.
alter table support.tickets alter column reporter_id drop not null;
alter table support.tickets add column contact_email varchar(320);
alter table support.tickets add constraint ck_tickets_reporter check (reporter_id is not null or contact_email is not null);
