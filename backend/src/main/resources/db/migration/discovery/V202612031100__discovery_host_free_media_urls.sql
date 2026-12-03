-- Club cards stored avatar and banner URLs with the site's host, which broke images when the site moved to a new
-- address (the CSP allows images from 'self' only). Keep just the path; the projector stores paths from now on.
update discovery.club_cards
set avatar_url = regexp_replace(avatar_url, '^https?://[^/]+', ''),
    banner_url = regexp_replace(banner_url, '^https?://[^/]+', '')
where avatar_url ~ '^https?://' or banner_url ~ '^https?://';
