-- E39-S02: a custom emoji can be reported: a club's to that club's queue, the Community's to admins.
alter table report.reports drop constraint reports_target_type_check;
alter table report.reports add constraint reports_target_type_check
    check (target_type in ('POST', 'COMMENT', 'MESSAGE', 'USER', 'DIRECT_MESSAGE', 'COMMUNITY_POST', 'ROOM_MESSAGE', 'EMOJI'));
