package com.shmki.pmt;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import static com.shmki.pmt.Dtos.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/projects/{p}/tasks")
@io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
public class TaskController {
  private final ProjectService s;

  public TaskController(ProjectService s) {
    this.s = s;
  }

  private Long uid(Jwt j) {
    return Long.valueOf(j.getSubject());
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TaskView create(@AuthenticationPrincipal Jwt j, @PathVariable Long p, @Valid @RequestBody TaskInput in) {
    return s.createTask(p, uid(j), in);
  }

  @GetMapping
  public PageView<TaskView> list(@AuthenticationPrincipal Jwt j, @PathVariable Long p,
      @RequestParam(required = false) Status status, @RequestParam(required = false) Priority priority,
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
      @RequestParam(defaultValue = "id") String sort, @RequestParam(defaultValue = "asc") String direction) {
    return s.listTasks(p, uid(j), status, priority, page, size, sort, direction);
  }

  @GetMapping("/{t}")
  public TaskView get(@AuthenticationPrincipal Jwt j, @PathVariable Long p, @PathVariable Long t) {
    return s.getTask(p, uid(j), t);
  }

  @PutMapping("/{t}")
  public TaskView update(@AuthenticationPrincipal Jwt j, @PathVariable Long p, @PathVariable Long t,
      @Valid @RequestBody TaskInput in) {
    return s.updateTask(p, uid(j), t, in);
  }

  @PatchMapping("/{t}/status")
  public TaskView status(@AuthenticationPrincipal Jwt j, @PathVariable Long p, @PathVariable Long t,
      @Valid @RequestBody StatusInput in) {
    return s.status(p, uid(j), t, in);
  }

  @DeleteMapping("/{t}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@AuthenticationPrincipal Jwt j, @PathVariable Long p, @PathVariable Long t) {
    s.deleteTask(p, uid(j), t);
  }

  @GetMapping("/{t}/assignees")
  public List<Long> assignees(@AuthenticationPrincipal Jwt j, @PathVariable Long p, @PathVariable Long t) {
    return s.getTask(p, uid(j), t).assigneeIds();
  }

  @PostMapping("/{t}/assignees")
  public TaskView assign(@AuthenticationPrincipal Jwt j, @PathVariable Long p, @PathVariable Long t,
      @Valid @RequestBody AssignmentInput in) {
    return s.assign(p, uid(j), t, in);
  }

  @DeleteMapping("/{t}/assignees/{u}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void unassign(@AuthenticationPrincipal Jwt j, @PathVariable Long p, @PathVariable Long t,
      @PathVariable Long u) {
    s.unassign(p, uid(j), t, u);
  }
}
