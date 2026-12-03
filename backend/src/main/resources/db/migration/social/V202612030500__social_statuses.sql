-- E32-S06: presence like Discord's. Whether someone is connected lives in Redis; what they chose lives here:
-- AUTO (online/away from activity), BUSY (shown busy; notifications aren't emailed), INVISIBLE (shown offline), and a
-- custom status (text and emoji) that clears itself at expires_at.
create table social.statuses
(
    user_id    uuid primary key,
    mode       varchar(16) not null default 'AUTO' check (mode in ('AUTO', 'BUSY', 'INVISIBLE')),
    text       varchar(80),
    emoji      varchar(32),
    expires_at timestamptz
);
