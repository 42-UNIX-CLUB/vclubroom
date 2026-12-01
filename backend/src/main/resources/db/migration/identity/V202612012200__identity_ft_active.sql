-- E28-S02: whether the linked 42 account is still active (a cursus not ended and not blackholed), read at each Login
-- with 42 and sent to first-party platforms as ft_active. Null: unknown (local accounts, or 42 sent no cursus).
alter table identity.users add column ft_active boolean;
