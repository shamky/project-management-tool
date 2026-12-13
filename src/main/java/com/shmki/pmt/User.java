package com.shmki.pmt;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name = "users")
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;
  @Column(nullable = false, length = 100)
  String name;
  @Column(nullable = false, unique = true, length = 254)
  String email;
  @Column(name = "password_hash", nullable = false)
  String passwordHash;
  @Column(nullable = false, updatable = false)
  Instant createdAt;

  @PrePersist
  void initialize() {
    createdAt = Instant.now();
  }

  protected User() {
  }
}
