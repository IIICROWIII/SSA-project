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

@RestController
@RequestMapping("/api/v1/ui/cases")
public class FrontendCaseController {
    private final FrontendCaseFacade cases;

    public FrontendCaseController(FrontendCaseFacade cases) {
        this.cases = cases;
    }

    @PostMapping
    public ResponseEntity<FrontendCaseResponse> create(@Valid @RequestBody FrontendCreateCaseRequest request) {
        FrontendCaseResponse created = cases.create(request);
        return ResponseEntity.created(URI.create("/api/v1/ui/cases/" + created.id())).body(created);
    }

    @GetMapping
    public List<FrontendCaseResponse> list() {
        return cases.list();
    }

    @GetMapping("/{id}")
    public FrontendCaseResponse get(@PathVariable UUID id) {
        return cases.get(id);
    }
}
