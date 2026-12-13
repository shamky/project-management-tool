package com.shmki.pmt;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public final class Dtos {
  public record Register(@NotBlank @Size(max = 100) String name, @NotBlank @Email @Size(max = 254) String email,
      @NotBlank @Size(min = 8, max = 72) String password) {
  }

  public record Login(@NotBlank @Email @Size(max = 254) String email, @NotBlank @Size(max = 72) String password) {
  }

  public record Token(String accessToken, String tokenType, long expiresIn) {
  }

  public record UserView(Long id, String name, String email) {
  }

  public record ProjectInput(@NotBlank @Size(max = 120) String name, @Size(max = 2000) String description) {
  }

  public record ProjectView(Long id, String name, String description, Role myRole, Instant createdAt,
      Instant updatedAt) {
  }

  public record MemberInput(@NotNull @Positive Long userId, @NotNull Role role) {
  }

  public record RoleInput(@NotNull Role role) {
  }

  public record MemberView(Long userId, String name, Role role, Instant joinedAt) {
  }

  public record TaskInput(@NotBlank @Size(max = 160) String title, @Size(max = 2000) String description,
      @NotNull Priority priority, LocalDate dueDate) {
  }

  public record StatusInput(@NotNull Status status) {
  }

  public record AssignmentInput(@NotEmpty @Size(max = 100) List<@NotNull @Positive Long> userIds) {
  }

  public record TaskView(Long id, Long projectId, Long createdBy, String title, String description, Status status,
      Priority priority, LocalDate dueDate, List<Long> assigneeIds, Instant createdAt, Instant updatedAt) {
  }

  public record Summary(long totalTasks, long completedTasks, long pendingTasks, long overdueTasks,
      double completionPercentage) {
  }

  public record PageView<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
    static <T> PageView<T> of(org.springframework.data.domain.Page<T> p) {
      return new PageView<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }
  }
}
