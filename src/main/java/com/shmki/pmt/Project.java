package com.shmki.pmt;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name = "projects")
public class Project {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;
  @Column(nullable = false, length = 120)
  String name;
  @Column(length = 2000)
  String description;
  @Column(nullable = false)
  Instant updatedAt;
  @Column(nullable = false, updatable = false)
  Instant createdAt;

  @PrePersist
  void initialize() {
    createdAt = Instant.now();
    updatedAt = createdAt;
  }

  @PreUpdate
  void touch() {
    updatedAt = Instant.now();
  }

  protected Project() {
  }
}
