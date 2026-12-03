-- E32-S04: reactions store the emoji itself, not a code of the fixed set (D-26, now replaced by D-69).
update forum.reactions set emoji = case emoji
    when 'thumbs_up' then '👍' when 'heart' then '❤️' when 'laugh' then '😂'
    when 'party' then '🎉' when 'wow' then '😮' when 'sad' then '😢' else emoji end
where emoji in ('thumbs_up', 'heart', 'laugh', 'party', 'wow', 'sad');
