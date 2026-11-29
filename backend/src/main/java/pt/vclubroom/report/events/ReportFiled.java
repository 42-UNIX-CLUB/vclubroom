package pt.vclubroom.report.events;

import java.util.UUID;

/** A new report (E25-S02): clubId null means it's for platform admins. */
public record ReportFiled(UUID reportId, UUID clubId, String targetType) {
}
