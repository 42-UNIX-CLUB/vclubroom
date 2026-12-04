/** Custom emoji (E39): each club's own set, and the Community's, used in reactions, chat and posts. */
@ApplicationModule(displayName = "Emoji", allowedDependencies = {"shared", "identity::api", "membership::api", "club::api", "media::api", "audit::api"})
package pt.vclubroom.emoji;

import org.springframework.modulith.ApplicationModule;
