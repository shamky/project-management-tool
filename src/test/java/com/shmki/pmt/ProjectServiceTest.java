package com.shmki.pmt;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static com.shmki.pmt.Dtos.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {
  @Mock
  ProjectRepository projects;
  @Mock
  ProjectMemberRepository members;
  @Mock
  UserRepository users;
  @Mock
  TaskRepository tasks;
  @Mock
  TaskAssignmentRepository assignments;
  @InjectMocks
  ProjectService service;

  @Test
  void outsiderCannotRead() {
    when(members.findByProjectIdAndUserId(1L, 2L)).thenReturn(Optional.empty());
    assertEquals(404, assertThrows(ApiException.class, () -> service.get(1L, 2L)).status.value());
  }

  @Test
  void memberCannotDeleteProject() {
    var p = new Project();
    var m = new ProjectMember();
    m.role = Role.MEMBER;
    when(projects.lock(1L)).thenReturn(Optional.of(p));
    when(members.findByProjectIdAndUserId(1L, 2L)).thenReturn(Optional.of(m));
    assertEquals(403, assertThrows(ApiException.class, () -> service.delete(1L, 2L)).status.value());
    verify(projects, never()).delete(any());
  }

  @Test
  void invalidPageRejected() {
    assertThrows(ApiException.class, () -> ProjectService.page(0, 101, "id", "asc", Set.of("id")));
  }

  @Test
  void emptySummary() {
    when(members.findByProjectIdAndUserId(1L, 2L)).thenReturn(Optional.of(new ProjectMember()));
    assertEquals(0.0, service.summary(1L, 2L).completionPercentage());
  }
}
