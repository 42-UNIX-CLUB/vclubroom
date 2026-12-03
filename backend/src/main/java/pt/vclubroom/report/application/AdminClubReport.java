package pt.vclubroom.report.application;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * One reported piece of club content in the admins' queue across all clubs (E34-S06): the latest report about it, how
 * many people reported it and since when, and every open report's id (deciding them closes the item).
 */
public record AdminClubReport(ReportView report, String clubSlug, String clubName, int reporters, Instant firstReportedAt,
                              List<UUID> reportIds) {
}
