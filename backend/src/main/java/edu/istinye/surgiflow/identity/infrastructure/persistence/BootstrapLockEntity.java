package edu.istinye.surgiflow.identity.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "application_user_bootstrap_lock")
public class BootstrapLockEntity {
    @Id private Short id;
    protected BootstrapLockEntity() { }
    public Short getId() { return id; }
}
