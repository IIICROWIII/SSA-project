package edu.istinye.surgiflow.scheduling.api;

import edu.istinye.surgiflow.scheduling.application.ProposeScheduleCandidatesUseCase;
import edu.istinye.surgiflow.scheduling.domain.ScheduleCandidateProposal;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestAttribute;
import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import edu.istinye.surgiflow.shared.ApiAuthenticationInterceptor;

@RestController
@RequestMapping("/api/v1/cases/{caseId}/schedule-candidates")
public class ScheduleCandidateController {
    private final ProposeScheduleCandidatesUseCase proposeCandidates;
    public ScheduleCandidateController(ProposeScheduleCandidatesUseCase proposeCandidates) {
        this.proposeCandidates = proposeCandidates;
    }
    @GetMapping
    public ScheduleCandidateProposal propose(@PathVariable UUID caseId,
            @RequestParam(defaultValue = "30") int stepMinutes,
            @RequestParam(defaultValue = "20") int maxCandidates,
            @RequestAttribute(ApiAuthenticationInterceptor.USER_ATTRIBUTE) ApplicationUser actor) {
        return proposeCandidates.propose(caseId, stepMinutes, maxCandidates, actor);
    }
}
