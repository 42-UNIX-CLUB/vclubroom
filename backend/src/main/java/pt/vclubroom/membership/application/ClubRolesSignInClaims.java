package pt.vclubroom.membership.application;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pt.vclubroom.club.api.ClubCatalog;
import pt.vclubroom.club.api.ClubSnapshot;
import pt.vclubroom.identity.api.SignInClaims;
import pt.vclubroom.membership.api.ClubAuthorization;
import pt.vclubroom.membership.api.ClubPermission;
import pt.vclubroom.membership.domain.ClubRole;
import pt.vclubroom.membership.persistence.ClubRoleRepository;

/**
 * The "clubs" claim apps get with "clubs:roles" (E31-S02): one entry per active membership in an active club, by slug.
 * owner: whether they own it. permissions: everything they can do in the club; owners hold every permission (owner
 * decision U-17, option B: an owner could give themselves any role anyway). roles: the names of their club roles other
 * than the built-in Owner and Member.
 */
@Component
class ClubRolesSignInClaims implements SignInClaims {

    static final String SCOPE = "clubs:roles";

    private final ClubAuthorization memberships;
    private final ClubCatalog clubs;
    private final ClubRoleRepository roles;

    ClubRolesSignInClaims(ClubAuthorization memberships, ClubCatalog clubs, ClubRoleRepository roles) {
        this.memberships = memberships;
        this.clubs = clubs;
        this.roles = roles;
    }

    @Override
    public String scope() {
        return SCOPE;
    }

    @Override
    public String claim() {
        return "clubs";
    }

    @Override
    @Transactional(readOnly = true)
    public Object valueFor(UUID userId) {
        ArrayList<Object> entries = new ArrayList<>();
        clubs.findByIds(memberships.clubIdsOf(userId)).values().stream()
            .filter(ClubSnapshot::isActive)
            .sorted(java.util.Comparator.comparing(ClubSnapshot::slug))
            .forEach(club -> {
                List<ClubRole> held = roles.findHeldRoles(club.id(), userId);
                EnumSet<ClubPermission> granted = EnumSet.noneOf(ClubPermission.class);
                if (held.stream().anyMatch(ClubRole::isOwner)) {
                    granted.addAll(EnumSet.allOf(ClubPermission.class));                 // U-17: owners hold every permission
                } else {
                    held.forEach(r -> granted.addAll(r.effectivePermissions()));
                }
                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("slug", club.slug());
                entry.put("owner", held.stream().anyMatch(ClubRole::isOwner));
                entry.put("permissions", new ArrayList<>(granted.stream().map(Enum::name).toList()));
                entry.put("roles", new ArrayList<>(held.stream().filter(r -> !r.isSystem())
                    .sorted(java.util.Comparator.comparingInt(ClubRole::position)).map(ClubRole::name).toList()));
                entries.add(entry);
            });
        return entries;
    }
}
