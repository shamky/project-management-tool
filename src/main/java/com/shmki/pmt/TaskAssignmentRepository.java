package com.shmki.pmt;

import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;

public interface TaskAssignmentRepository extends JpaRepository<TaskAssignment, Long> {
  List<TaskAssignment> findByTaskId(Long id);

  boolean existsByTaskIdAndMemberUserId(Long task, Long user);

  Optional<TaskAssignment> findByTaskIdAndMemberUserId(Long task, Long user);
}
