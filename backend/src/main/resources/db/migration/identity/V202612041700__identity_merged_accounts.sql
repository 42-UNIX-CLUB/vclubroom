-- E37-S04: an account merged into another is closed: it keeps its login (reserved, and old links lead to the account
-- that stays) and loses its sign-in methods, which moved over.
alter table identity.users add column merged_into uuid references identity.users (id);
alter table identity.users add column merged_at timestamptz;
alter table identity.users drop constraint ck_users_sign_in_method;
alter table identity.users add constraint ck_users_sign_in_method
    check (ft_id is not null or password_hash is not null or merged_into is not null);
