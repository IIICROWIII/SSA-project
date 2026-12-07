package edu.istinye.surgiflow.cases.infrastructure.persistence;

import edu.istinye.surgiflow.cases.domain.CasePriority;
import edu.istinye.surgiflow.cases.domain.CaseStatus;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "surgery_cases")
public class SurgeryCaseEntity {
    @Id
    private UUID id;

    @Column(name = "case_code", nullable = false, unique = true, length = 20)
    private String caseCode;

    @Column(name = "requester_reference", nullable = false, length = 80)
    private String requesterReference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private CasePriority priority;

    @Column(name = "expected_duration_minutes", nullable = false)
    private int expectedDurationMinutes;

    @Column(name = "requested_window_start", nullable = false)
    private Instant requestedWindowStart;

    @Column(name = "requested_window_end", nullable = false)
    private Instant requestedWindowEnd;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "surgery_case_capabilities", joinColumns = @JoinColumn(name = "case_id"))
    @Column(name = "capability", nullable = false, length = 80)
    private Set<String> requiredCapabilities = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private CaseStatus status;

    @Version
    private long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected SurgeryCaseEntity() { }

    public SurgeryCaseEntity(UUID id, String caseCode, String requesterReference, CasePriority priority,
                             int expectedDurationMinutes, Instant requestedWindowStart,
                             Instant requestedWindowEnd, Set<String> requiredCapabilities,
                             CaseStatus status, Instant createdAt) {
        this.id = id;
        this.caseCode = caseCode;
        this.requesterReference = requesterReference;
        this.priority = priority;
        this.expectedDurationMinutes = expectedDurationMinutes;
        this.requestedWindowStart = requestedWindowStart;
        this.requestedWindowEnd = requestedWindowEnd;
        this.requiredCapabilities = new HashSet<>(requiredCapabilities);
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getCaseCode() { return caseCode; }
    public String getRequesterReference() { return requesterReference; }
    public CasePriority getPriority() { return priority; }
    public int getExpectedDurationMinutes() { return expectedDurationMinutes; }
    public Instant getRequestedWindowStart() { return requestedWindowStart; }
    public Instant getRequestedWindowEnd() { return requestedWindowEnd; }
    public Set<String> getRequiredCapabilities() { return Set.copyOf(requiredCapabilities); }
    public CaseStatus getStatus() { return status; }
    public void markScheduled() { this.status = CaseStatus.SCHEDULED; }
    public void markCancelled() { this.status = CaseStatus.CANCELLED; }
    public long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
}
