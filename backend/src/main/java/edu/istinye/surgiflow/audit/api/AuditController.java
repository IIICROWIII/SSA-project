package edu.istinye.surgiflow.audit.api;

import edu.istinye.surgiflow.audit.application.AuditLogService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit")
public class AuditController {
    private final AuditLogService audit;
    public AuditController(AuditLogService audit) { this.audit = audit; }
    @GetMapping
    public List<AuditEventResponse> list(@RequestParam(required = false) String entityId) { return audit.list(entityId); }
}
