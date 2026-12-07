package edu.istinye.surgiflow.integration.frontend.cases;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestAttribute;
import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import edu.istinye.surgiflow.shared.ApiAuthenticationInterceptor;
import edu.istinye.surgiflow.cases.application.CancelSurgeryCaseUseCase;
import edu.istinye.surgiflow.cases.api.CancelCaseRequest;

@RestController
@RequestMapping("/api/v1/ui/cases")
public class FrontendCaseController {
    private final FrontendCaseFacade cases;
    private final CancelSurgeryCaseUseCase cancelCase;

    public FrontendCaseController(FrontendCaseFacade cases, CancelSurgeryCaseUseCase cancelCase) {
        this.cases = cases;
        this.cancelCase = cancelCase;
    }

    @PostMapping
    public ResponseEntity<FrontendCaseResponse> create(@Valid @RequestBody FrontendCreateCaseRequest request,
            @RequestAttribute(ApiAuthenticationInterceptor.USER_ATTRIBUTE) ApplicationUser actor) {
        FrontendCaseResponse created = cases.create(request, actor);
        return ResponseEntity.created(URI.create("/api/v1/ui/cases/" + created.id())).body(created);
    }

    @GetMapping
    public List<FrontendCaseResponse> list(@RequestAttribute(ApiAuthenticationInterceptor.USER_ATTRIBUTE) ApplicationUser actor) {
        return cases.list(actor);
    }

    @GetMapping("/{id}")
    public FrontendCaseResponse get(@PathVariable UUID id,
            @RequestAttribute(ApiAuthenticationInterceptor.USER_ATTRIBUTE) ApplicationUser actor) {
        return cases.get(id, actor);
    }

    @PostMapping("/{id}/cancel")
    public FrontendCaseResponse cancel(@PathVariable UUID id, @Valid @RequestBody CancelCaseRequest request,
            @RequestAttribute(ApiAuthenticationInterceptor.USER_ATTRIBUTE) ApplicationUser actor) {
        cancelCase.cancel(id, request.reason(), actor);
        return cases.get(id, actor);
    }
}
