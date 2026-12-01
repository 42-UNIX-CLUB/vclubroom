-- E27-S04: when each person last read a conversation, so nobody is notified about one they're reading.
alter table conversation.participants add column last_read_at timestamptz;
