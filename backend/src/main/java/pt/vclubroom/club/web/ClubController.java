package pt.vclubroom.club.web;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.club.application.ClubQueryService;
import pt.vclubroom.club.application.ClubService;
import pt.vclubroom.club.web.dto.ClubEraResponse;
import pt.vclubroom.club.web.dto.ClubResponse;
import pt.vclubroom.club.web.dto.CreateClubRequest;
import pt.vclubroom.club.web.dto.UpdateClubRequest;
import pt.vclubroom.shared.security.AuthenticatedUser;

/** /api/** requires a logged-in user (SecurityConfig). */
@RestController
class ClubController {

    private final ClubService clubs;
    private final ClubQueryService queries;

    ClubController(ClubService clubs, ClubQueryService queries) {
        this.clubs = clubs;
        this.queries = queries;
    }

    @PostMapping("/api/clubs")
    @ResponseStatus(HttpStatus.CREATED)
    ClubResponse requestCreation(@AuthenticationPrincipal AuthenticatedUser me,
                                 @Valid @RequestBody CreateClubRequest request) {
        return ClubResponse.from(clubs.requestCreation(me.actor(), request.toCommand()));
    }

    @GetMapping("/api/clubs/{idOrSlug}")
    ClubResponse get(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("idOrSlug") String idOrSlug) {
        return ClubResponse.from(queries.get(me.actor(), idOrSlug));
    }

    @PatchMapping("/api/clubs/{clubId}")
    ClubResponse update(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("clubId") UUID clubId,
                        @Valid @RequestBody UpdateClubRequest request) {
        return ClubResponse.from(clubs.updateProfile(me.actor(), clubId, request.toCommand()));
    }

    /** Who ran the club when: same visibility as the club itself (club.md §7). */
    record SlugRequest(String slug) { }

    /** E04-S05: change the club's address; the old one keeps working. */
    @org.springframework.web.bind.annotation.PutMapping("/api/clubs/{clubId}/slug")
    ClubResponse changeSlug(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("clubId") UUID clubId,
                            @org.springframework.web.bind.annotation.RequestBody SlugRequest request) {
        return ClubResponse.from(clubs.changeSlug(me.actor(), clubId, request == null ? null : request.slug()));
    }

    @GetMapping("/api/clubs/{idOrSlug}/eras")
    List<ClubEraResponse> eras(@AuthenticationPrincipal AuthenticatedUser me, @PathVariable("idOrSlug") String idOrSlug) {
        return queries.get(me.actor(), idOrSlug).eras().stream().map(ClubEraResponse::from).toList();
    }

    @GetMapping("/api/me/club-requests")
    List<ClubResponse> myRequests(@AuthenticationPrincipal AuthenticatedUser me) {
        return queries.myRequests(me.actor()).stream().map(ClubResponse::from).toList();
    }
}
