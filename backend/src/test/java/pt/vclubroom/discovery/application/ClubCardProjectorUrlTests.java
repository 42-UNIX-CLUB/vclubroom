package pt.vclubroom.discovery.application;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Club card images are stored without the site's host, so they survive a move to a new address. */
class ClubCardProjectorUrlTests {

    @Test
    void keepsOnlyThePathAndQuery() {
        assertThat(ClubCardProjector.hostFree("https://42clubroom.ensui.dev/media-public/club_avatar/2026/11/a.png"))
            .isEqualTo("/media-public/club_avatar/2026/11/a.png");
        assertThat(ClubCardProjector.hostFree("http://localhost:5173/media-public/x?v=2")).isEqualTo("/media-public/x?v=2");
        assertThat(ClubCardProjector.hostFree("/media-public/already")).isEqualTo("/media-public/already");
        assertThat(ClubCardProjector.hostFree(null)).isNull();
    }
}
