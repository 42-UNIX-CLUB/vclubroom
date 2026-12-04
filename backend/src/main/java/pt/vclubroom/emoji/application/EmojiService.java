package pt.vclubroom.emoji.application;

import java.time.Clock;
import java.time.Instant;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.vclubroom.audit.api.AuditTrail;
import pt.vclubroom.club.api.ClubCatalog;
import pt.vclubroom.media.api.MediaCatalog;
import pt.vclubroom.media.api.MediaPurpose;
import pt.vclubroom.media.api.MediaView;
import pt.vclubroom.membership.api.ClubAuthorization;
import pt.vclubroom.membership.api.ClubPermission;
import pt.vclubroom.shared.error.BusinessRuleException;
import pt.vclubroom.shared.error.ForbiddenException;
import pt.vclubroom.shared.error.InvalidRequestException;
import pt.vclubroom.shared.error.NotFoundException;
import pt.vclubroom.shared.security.Actor;

/**
 * E39-S01: a club's emoji, managed by whoever holds Manage emoji (owners do); the Community's by admins. Admins may
 * remove any emoji. Names are 2 to 32 of a-z, 0-9 and _, unique within the set; at most 50 per set.
 */
@Service
public class EmojiService implements pt.vclubroom.emoji.api.EmojiCatalog {

    public static final int MAX_PER_SET = 50;
    static final Pattern NAME = Pattern.compile("[a-z0-9_]{2,32}");

    private final JdbcTemplate jdbc;
    private final ClubAuthorization members;
    private final ClubCatalog clubs;
    private final MediaCatalog media;
    private final AuditTrail audit;
    private final pt.vclubroom.identity.api.UserDirectory users;
    private final Clock clock;

    EmojiService(JdbcTemplate jdbc, ClubAuthorization members, ClubCatalog clubs, MediaCatalog media, AuditTrail audit,
                 pt.vclubroom.identity.api.UserDirectory users, Clock clock) {
        this.jdbc = jdbc;
        this.members = members;
        this.clubs = clubs;
        this.media = media;
        this.audit = audit;
        this.users = users;
        this.clock = clock;
    }

    public record NewEmoji(String name, UUID mediaId, UUID posterId, boolean animated) { }

    private record Row(UUID id, UUID clubId, String name, UUID mediaId, UUID posterId, boolean animated, UUID createdBy, Instant createdAt) { }

    /** A club's set (its members and admins), or the Community's (clubId null: anyone signed in), by name. */
    @Transactional(readOnly = true)
    public List<EmojiView> list(Actor actor, UUID clubId) {
        if (clubId != null) {
            clubs.require(clubId);
            if (!actor.admin() && !members.isActiveMember(clubId, actor.userId())) {
                throw new ForbiddenException("NOT_A_MEMBER", "Only the club's members see its emoji.");
            }
        }
        return views(rows(clubId), canManage(actor, clubId));
    }

    @Transactional
    public EmojiView add(Actor actor, UUID clubId, NewEmoji request) {
        requireManager(actor, clubId);
        if (clubId != null && !clubs.require(clubId).isActive()) {
            throw new BusinessRuleException("CLUB_NOT_ACTIVE", "This club is archived.");
        }
        String name = request == null || request.name() == null ? "" : request.name().strip().replace(":", "").toLowerCase(java.util.Locale.ROOT);
        if (!NAME.matcher(name).matches()) {
            throw new InvalidRequestException("EMOJI_NAME_INVALID", "Names are 2 to 32 characters: a to z, 0 to 9 and _.");
        }
        if (request.mediaId() == null) {
            throw new InvalidRequestException("EMOJI_IMAGE_REQUIRED", "Upload an image for the emoji.");
        }
        Integer count = jdbc.queryForObject("select count(*) from emoji.emoji where club_id is not distinct from ?", Integer.class, clubId);
        if (count != null && count >= MAX_PER_SET) {
            throw new BusinessRuleException("EMOJI_LIMIT_REACHED", "A set has at most " + MAX_PER_SET + " emoji. Remove one first.");
        }
        List<UUID> files = new ArrayList<>(List.of(request.mediaId()));
        if (request.posterId() != null) {
            files.add(request.posterId());
        }
        media.attach(files, actor.userId(), MediaPurpose.EMOJI);
        UUID id = UUID.randomUUID();
        try {
            jdbc.update("""
                insert into emoji.emoji (id, club_id, name, media_id, poster_id, animated, created_by, created_at)
                values (?, ?, ?, ?, ?, ?, ?, ?)""", id, clubId, name, request.mediaId(), request.posterId(), request.animated(),
                actor.userId(), Timestamp.from(now()));
        } catch (DuplicateKeyException e) {
            throw new BusinessRuleException("EMOJI_NAME_TAKEN", "There's already an emoji called :" + name + ":.");
        }
        audit.record(actor.userId(), "EMOJI_ADDED", "EMOJI", id.toString(), ":" + name + ":",
            clubId == null ? Map.of("set", "community") : Map.of("clubId", clubId.toString()));
        return views(List.of(new Row(id, clubId, name, request.mediaId(), request.posterId(), request.animated(), actor.userId(), now())), true).get(0);
    }

    /** Whoever manages the set removes one; admins remove any. Where it was used, it shows as :name: from then on. */
    @Transactional
    public void remove(Actor actor, UUID emojiId) {
        Row row = jdbc.query("select * from emoji.emoji where id = ?", (rs, n) -> row(rs), emojiId).stream().findFirst()
            .orElseThrow(() -> new NotFoundException("EMOJI_NOT_FOUND", "This emoji doesn't exist."));
        if (!actor.admin()) {
            requireManager(actor, row.clubId());
        }
        jdbc.update("delete from emoji.emoji where id = ?", emojiId);
        audit.record(actor.userId(), "EMOJI_REMOVED", "EMOJI", emojiId.toString(), ":" + row.name() + ":",
            row.clubId() == null ? Map.of("set", "community") : Map.of("clubId", row.clubId().toString()));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(UUID clubId, String token) {
        var m = pt.vclubroom.emoji.api.EmojiCatalog.TOKEN.matcher(token == null ? "" : token);
        return m.matches() && Boolean.TRUE.equals(jdbc.queryForObject(
            "select exists (select 1 from emoji.emoji where club_id is not distinct from ? and name = ?)", Boolean.class, clubId, m.group(1)));
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Optional<EmojiRef> find(UUID emojiId) {
        return jdbc.query("select * from emoji.emoji where id = ?", (rs, n) -> row(rs), emojiId).stream().findFirst()
            .map(r -> new EmojiRef(r.id(), r.clubId(), r.createdBy(), r.name()));
    }

    /** Whether this person may add and remove emoji in that set (the Community's: admins). */
    @Transactional(readOnly = true)
    public boolean canManage(Actor actor, UUID clubId) {
        return clubId == null ? actor.admin() : members.hasPermission(clubId, actor, ClubPermission.EMOJI_MANAGE);
    }

    private void requireManager(Actor actor, UUID clubId) {
        if (!canManage(actor, clubId)) {
            throw new ForbiddenException("EMOJI_MANAGE_REQUIRED",
                clubId == null ? "Only admins manage the Community's emoji." : "You need Manage emoji in this club.");
        }
    }

    private List<Row> rows(UUID clubId) {
        return jdbc.query("select * from emoji.emoji where club_id is not distinct from ? order by name", (rs, n) -> row(rs), clubId);
    }

    private static Row row(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new Row(rs.getObject("id", UUID.class), rs.getObject("club_id", UUID.class), rs.getString("name"),
            rs.getObject("media_id", UUID.class), rs.getObject("poster_id", UUID.class), rs.getBoolean("animated"),
            rs.getObject("created_by", UUID.class), rs.getTimestamp("created_at").toInstant());
    }

    private List<EmojiView> views(List<Row> rows, boolean manager) {
        List<UUID> ids = rows.stream().<UUID>mapMulti((r, out) -> { out.accept(r.mediaId()); if (r.posterId() != null) out.accept(r.posterId()); }).toList();
        Map<UUID, MediaView> files = ids.isEmpty() ? Map.of() : media.resolve(ids);
        var adders = manager && !rows.isEmpty() ? users.findByIds(rows.stream().map(Row::createdBy).collect(java.util.stream.Collectors.toSet()))
            : Map.<UUID, pt.vclubroom.identity.api.UserSummary>of();
        return rows.stream().filter(r -> files.containsKey(r.mediaId())).map(r -> new EmojiView(r.id(), r.clubId(), r.name(),
            files.get(r.mediaId()).url(), r.posterId() == null || !files.containsKey(r.posterId()) ? null : files.get(r.posterId()).url(),
            r.animated(), manager ? adders.get(r.createdBy()) : null, manager ? r.createdAt() : null)).filter(Objects::nonNull).toList();
    }

    private Instant now() {
        return clock.instant();
    }
}
