package edu.istinye.surgiflow.cases.api;

import edu.istinye.surgiflow.cases.application.CreateSurgeryCaseCommand;
import edu.istinye.surgiflow.cases.application.CreateSurgeryCaseUseCase;
import edu.istinye.surgiflow.cases.application.GetSurgeryCaseUseCase;
import edu.istinye.surgiflow.cases.domain.RequestedWindow;
import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cases")
public class SurgeryCaseController {
    private final CreateSurgeryCaseUseCase createCase;
    private final GetSurgeryCaseUseCase getCase;

    public SurgeryCaseController(CreateSurgeryCaseUseCase createCase, GetSurgeryCaseUseCase getCase) {
        this.createCase = createCase;
        this.getCase = getCase;
    }

    @PostMapping
    public ResponseEntity<SurgeryCaseResponse> create(@Valid @RequestBody CreateSurgeryCaseRequest request) {
        SurgeryCase created = createCase.create(new CreateSurgeryCaseCommand(
                request.requesterReference(), request.priority(), request.expectedDurationMinutes(),
                new RequestedWindow(request.requestedWindowStart(), request.requestedWindowEnd()),
                request.requiredCapabilities()
        ));
        return ResponseEntity.created(URI.create("/api/v1/cases/" + created.id()))
                .body(SurgeryCaseResponse.from(created));
    }

    @GetMapping("/{id}")
    public SurgeryCaseResponse get(@PathVariable UUID id) {
        return SurgeryCaseResponse.from(getCase.get(id));
    }
}
