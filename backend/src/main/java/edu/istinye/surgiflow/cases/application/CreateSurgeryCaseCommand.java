package edu.istinye.surgiflow.cases.application;

import edu.istinye.surgiflow.cases.domain.CasePriority;
import edu.istinye.surgiflow.cases.domain.RequestedWindow;
import java.util.Set;

public record CreateSurgeryCaseCommand(
        String requesterReference,
        CasePriority priority,
        int expectedDurationMinutes,
        RequestedWindow requestedWindow,
        Set<String> requiredCapabilities
) { }
