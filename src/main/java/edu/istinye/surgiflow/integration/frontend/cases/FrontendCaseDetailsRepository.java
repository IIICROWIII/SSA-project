package edu.istinye.surgiflow.integration.frontend.cases;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FrontendCaseDetailsRepository extends JpaRepository<FrontendCaseDetailsEntity, UUID> { }
