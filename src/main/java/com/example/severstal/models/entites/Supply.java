package com.example.severstal.models.entites;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.UUID;

public class Supply {

    @Id
    @Column(name = "uuid", nullable = false, updatable = false, unique = true)
    private UUID uuid;

    @PrePersist
    public void ensureUuid() {
        if (this.uuid == null) {
            this.uuid = UUID.randomUUID();
        }
    }

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @OneToMany(mappedBy = "fruit", fetch = FetchType.LAZY)
    @JsonIgnore
    private ArrayList<Fruit> fruits = new ArrayList<>();

}
