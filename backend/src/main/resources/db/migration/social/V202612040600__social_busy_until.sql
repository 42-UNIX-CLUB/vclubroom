-- U-18: Busy ends by itself: by default at the next 04:00 Lisbon, or after 1 or 4 hours; null = until turned off.
alter table social.statuses add column busy_until timestamptz;
