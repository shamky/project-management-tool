package com.shmki.pmt;

import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;

public interface TaskRepository extends JpaRepository<Task, Long> {
  Optional<Task> findByIdAndProjectId(Long id, Long projectId);

  @Query("select t from Task t where t.project.id=:p and (:s is null or t.status=:s) and (:q is null or t.priority=:q)")
  Page<Task> search(@Param("p") Long p, @Param("s") Status s, @Param("q") Priority q, Pageable page);

  long countByProjectId(Long id);

  long countByProjectIdAndStatus(Long id, Status status);

  long countByProjectIdAndStatusNotAndDueDateBefore(Long id, Status status, java.time.LocalDate date);
}
