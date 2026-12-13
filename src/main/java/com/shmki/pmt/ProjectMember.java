package com.shmki.pmt;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name = "project_members")
public class ProjectMember {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;
  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "project_id")
  Project project;
  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "user_id")
  User user;
  @Enumerated(EnumType.STRING)
  @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
  @Column(nullable = false, length = 16)
  Role role;
  @Column(nullable = false, updatable = false)
  Instant createdAt;

  @PrePersist
  void initialize() {
    createdAt = Instant.now();
  }

  protected ProjectMember() {
  }
}
