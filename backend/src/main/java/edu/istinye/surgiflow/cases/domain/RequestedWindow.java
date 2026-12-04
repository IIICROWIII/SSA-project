package edu.istinye.surgiflow.cases.domain;

import java.time.Instant;
import java.util.Objects;

public record RequestedWindow(Instant startsAt, Instant endsAt) {
    public RequestedWindow {
        Objects.requireNonNull(startsAt, "startsAt is required");
        Objects.requireNonNull(endsAt, "endsAt is required");
        if (!endsAt.isAfter(startsAt)) {
            throw new IllegalArgumentException("Requested window end must be after its start");
        }
    }
}
