package edu.istinye.surgiflow.integration.frontend.cases;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "frontend_case_details")
public class FrontendCaseDetailsEntity {
    @Id
    @Column(name = "case_id", nullable = false)
    private UUID caseId;

    @Column(name = "procedure_name", nullable = false, length = 180)
    private String procedure;

    @Column(name = "surgeon_id", nullable = false, length = 80)
    private String surgeonId;

    @Column(name = "requested_by_id", nullable = false, length = 80)
    private String requestedById;

    @Column(name = "frontend_priority", nullable = false, length = 16)
    private String priority;

    @Column(name = "preferred_date", nullable = false)
    private LocalDate preferredDate;

    @Column(name = "preferred_window", nullable = false, length = 16)
    private String preferredWindow;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "frontend_case_equipment_types", joinColumns = @JoinColumn(name = "case_id"))
    @Column(name = "equipment_type", nullable = false, length = 80)
    private Set<String> requiredEquipmentTypes = new HashSet<>();

    @Column(name = "notes")
    private String notes;

    protected FrontendCaseDetailsEntity() { }

    public FrontendCaseDetailsEntity(UUID caseId, String procedure, String surgeonId, String requestedById,
                                     String priority, LocalDate preferredDate, String preferredWindow,
                                     Set<String> requiredEquipmentTypes, String notes) {
        this.caseId = caseId;
        this.procedure = procedure;
        this.surgeonId = surgeonId;
        this.requestedById = requestedById;
        this.priority = priority;
        this.preferredDate = preferredDate;
        this.preferredWindow = preferredWindow;
        this.requiredEquipmentTypes = new HashSet<>(requiredEquipmentTypes);
        this.notes = notes;
    }

    public UUID getCaseId() { return caseId; }
    public String getProcedure() { return procedure; }
    public String getSurgeonId() { return surgeonId; }
    public String getRequestedById() { return requestedById; }
    public String getPriority() { return priority; }
    public LocalDate getPreferredDate() { return preferredDate; }
    public String getPreferredWindow() { return preferredWindow; }
    public Set<String> getRequiredEquipmentTypes() { return Set.copyOf(requiredEquipmentTypes); }
    public String getNotes() { return notes; }
}
