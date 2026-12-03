-- E31-S02: every app may ask for people's clubs and roles ("clubs:roles"), with their consent.
update public.oauth2_registered_client
set scopes = scopes || ',clubs:roles'
where id in (select id from identity.oauth_apps)
  and not (',' || scopes || ',') like '%,clubs:roles,%';
