-- E31-S01: every app made in Settings › Your apps may sign people in (OpenID Connect): existing apps get "openid" too.
update public.oauth2_registered_client
set scopes = scopes || ',openid'
where id in (select id from identity.oauth_apps)
  and not (',' || scopes || ',') like '%,openid,%';
