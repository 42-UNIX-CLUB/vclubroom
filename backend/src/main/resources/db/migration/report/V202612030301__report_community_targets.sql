-- E32-S03: community posts and room messages can be reported; they go to admins and community moderators.
alter table report.reports drop constraint reports_target_type_check;
alter table report.reports add constraint reports_target_type_check
    check (target_type in ('POST', 'COMMENT', 'MESSAGE', 'USER', 'DIRECT_MESSAGE', 'COMMUNITY_POST', 'ROOM_MESSAGE'));
