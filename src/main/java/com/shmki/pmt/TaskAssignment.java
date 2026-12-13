package com.shmki.pmt;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name = "task_assignments")
public class TaskAssignment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;
  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "task_id")
  Task task;
  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "project_member_id")
  ProjectMember member;
  @Column(nullable = false, updatable = false)
  Instant createdAt;

  @PrePersist
  void initialize() {
    createdAt = Instant.now();
  }

  protected TaskAssignment() {
  }
}
