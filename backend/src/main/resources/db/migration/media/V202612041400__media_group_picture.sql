-- E38-S04: a group conversation's picture, private like chat attachments (only its people get a link).
alter table media.media_objects drop constraint media_objects_purpose_check;
alter table media.media_objects add constraint media_objects_purpose_check
    check (purpose in ('POST_ATTACHMENT', 'CHAT_ATTACHMENT', 'CLUB_AVATAR', 'CLUB_BANNER', 'EVENT_COVER', 'PROFILE_BANNER',
                       'GROUP_PICTURE'));
