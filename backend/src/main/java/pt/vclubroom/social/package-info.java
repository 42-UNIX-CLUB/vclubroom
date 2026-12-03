@ApplicationModule(displayName = "Social", allowedDependencies = {"shared", "identity::api", "identity::events", "club::events", "membership::events", "forum::events", "calendar::events", "club::api", "membership::api", "space::api", "media::api"})
package pt.vclubroom.social;
import org.springframework.modulith.ApplicationModule;
