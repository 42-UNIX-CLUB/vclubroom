package pt.vclubroom.club.web.dto;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

/** A club in the admin lists: the club as usual, plus whether it has lost every owner (E34-S06). */
public record AdminClubResponse(@JsonUnwrapped ClubResponse club, boolean ownerless) {
}
