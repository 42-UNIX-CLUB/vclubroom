-- E27-S04: direct messages can be reported too; they go to platform admins.
alter table report.reports drop constraint reports_target_type_check;
alter table report.reports add constraint reports_target_type_check
    check (target_type in ('POST', 'COMMENT', 'MESSAGE', 'USER', 'DIRECT_MESSAGE'));
