package pt.vclubroom.report.events;

import java.util.UUID;

/** Moderators or admins handled a report: the reporter is told it was, never how or by whom. */
public record ReportHandled(UUID reportId, UUID reporterId) {
}
