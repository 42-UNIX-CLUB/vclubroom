-- U-23 (owner, 2026-12-04, "a norm, not specific case exceptions"): every app may ask for platform:identity (whether
-- you're a 42 student, your 42 login, your status), and gets it only if you allow it on the consent screen. Trusted
-- apps had it added on trust; now every app has it. "Trusted" stays only as a Verified mark.
update public.oauth2_registered_client
set scopes = scopes || ',platform:identity'
where id in (select id from identity.oauth_apps)
  and not (',' || scopes || ',') like '%,platform:identity,%';
