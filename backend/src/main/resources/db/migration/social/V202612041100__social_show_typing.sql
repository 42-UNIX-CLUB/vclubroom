-- E40-S01: Settings › Privacy › "Show when I'm typing", on by default (owner, 2026-12-03). Invisible never shows it.
alter table social.settings add column show_typing boolean not null default true;
