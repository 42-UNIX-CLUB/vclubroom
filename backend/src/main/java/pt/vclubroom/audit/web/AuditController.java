package pt.vclubroom.audit.web;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pt.vclubroom.audit.application.AuditService;
import pt.vclubroom.audit.application.AuditService.AuditPage;

/** /api/admin/audit (E35-S02): the audit log, for admins (SecurityConfig limits /api/admin to them). */
@RestController
class AuditController {

    private final AuditService audit;

    AuditController(AuditService audit) {
        this.audit = audit;
    }

    @GetMapping("/api/admin/audit")
    AuditPage auditLog(@RequestParam(name = "action", required = false) String action,
                       @RequestParam(name = "actor", required = false) UUID actor,
                       @RequestParam(name = "from", required = false) Instant from,
                       @RequestParam(name = "to", required = false) Instant to,
                       @RequestParam(name = "before", required = false) Instant before) {
        return audit.page(action, actor, from, to, before);
    }

    @GetMapping("/api/admin/audit/actions")
    List<String> auditActions() {
        return audit.actions();
    }
}
