package pt.vclubroom.notification.application;

import java.util.Map;
import java.util.Set;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;
import pt.vclubroom.club.api.ClubCatalog;
import pt.vclubroom.identity.api.UserDirectory;
import pt.vclubroom.membership.api.ClubAuthorization;
import pt.vclubroom.membership.api.ClubPermission;
import pt.vclubroom.notification.domain.NotificationType;
import pt.vclubroom.report.events.ReportFiled;
import pt.vclubroom.report.events.ReportHandled;

/** Reports (E25-S02): the people who handle them hear of new ones; the reporter hears that theirs was handled. */
@Component
class ReportNotificationListener {

    private final NotificationDispatcher dispatcher;
    private final ClubAuthorization authorization;
    private final UserDirectory users;
    private final ClubCatalog clubs;

    ReportNotificationListener(NotificationDispatcher dispatcher, ClubAuthorization authorization, UserDirectory users,
                               ClubCatalog clubs) {
        this.dispatcher = dispatcher;
        this.authorization = authorization;
        this.users = users;
        this.clubs = clubs;
    }

    @ApplicationModuleListener
    void on(ReportFiled e) {
        boolean club = e.clubId() != null;
        dispatcher.dispatch(new NotificationDraft(NotificationType.REPORT_RECEIVED,
            "New report to review",
            club ? "Someone reported something in your club. Open the club's reports to look at it."
                 : "Someone reported a person. Open Admin › Reports to look at it.",
            club ? "/c/" + clubs.require(e.clubId()).slug() + "/settings/reports" : "/admin/reports",
            Map.of("reportId", e.reportId().toString()),
            "REPORT_RECEIVED:" + e.reportId()),
            club ? authorization.holdersOf(e.clubId(), ClubPermission.CONTENT_MODERATE) : Set.copyOf(users.adminIds()));
    }

    @ApplicationModuleListener
    void on(ReportHandled e) {
        dispatcher.dispatch(new NotificationDraft(NotificationType.REPORT_HANDLED,
            "Your report was handled", "Thanks for telling us. The people who look after this have dealt with it.",
            null, Map.of(), "REPORT_HANDLED:" + e.reportId()), Set.of(e.reporterId()));
    }
}
