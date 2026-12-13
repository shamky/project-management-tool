package com.shmki.pmt;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name = "tasks")
public class Task {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;
  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "project_id")
  Project project;
  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "created_by")
  User creator;
  @Column(nullable = false, length = 160)
  String title;
  @Column(length = 2000)
  String description;
  @Enumerated(EnumType.STRING)
  @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
  @Column(nullable = false, length = 16)
  Status status;
  @Enumerated(EnumType.STRING)
  @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
  @Column(nullable = false, length = 16)
  Priority priority;
  LocalDate dueDate;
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

  protected Task() {
  }
}
