package com.shmki.pmt;

import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shmki.pmt.Dtos.AssignmentInput;
import com.shmki.pmt.Dtos.MemberInput;
import com.shmki.pmt.Dtos.MemberView;
import com.shmki.pmt.Dtos.PageView;
import com.shmki.pmt.Dtos.ProjectInput;
import com.shmki.pmt.Dtos.ProjectView;
import com.shmki.pmt.Dtos.RoleInput;
import com.shmki.pmt.Dtos.StatusInput;
import com.shmki.pmt.Dtos.Summary;
import com.shmki.pmt.Dtos.TaskInput;
import com.shmki.pmt.Dtos.TaskView;

import org.springframework.data.domain.*;
import static com.shmki.pmt.Dtos.*;

@Service
@Transactional
public class ProjectService {
  private final ProjectRepository projects;
  private final ProjectMemberRepository members;
  private final UserRepository users;
  private final TaskRepository tasks;
  private final TaskAssignmentRepository assignments;

  public ProjectService(ProjectRepository projects, ProjectMemberRepository members, UserRepository users,
      TaskRepository tasks, TaskAssignmentRepository assignments) {
    this.projects = projects;
    this.members = members;
    this.users = users;
    this.tasks = tasks;
    this.assignments = assignments;
  }

  private ProjectMember member(Long p, Long u) {
    return members.findByProjectIdAndUserId(p, u).orElseThrow(ApiException::missing);
  }

  private ProjectMember write(Long p, Long u) {
    projects.lock(p).orElseThrow(ApiException::missing);
    return member(p, u);
  }

  private void manage(ProjectMember m) {
    if (m.role == Role.MEMBER)
      throw ApiException.forbidden();
  }

  private void owner(ProjectMember m) {
    if (m.role != Role.OWNER)
      throw ApiException.forbidden();
  }

  private ProjectView view(ProjectMember m) {
    var p = m.project;
    return new ProjectView(p.id, p.name, p.description, m.role, p.createdAt, p.updatedAt);
  }

  public ProjectView create(Long u, ProjectInput in) {
    var user = users.findById(u).orElseThrow(AuthService::invalid);
    var p = new Project();
    p.name = in.name().trim();
    p.description = in.description();
    projects.save(p);
    var m = new ProjectMember();
    m.project = p;
    m.user = user;
    m.role = Role.OWNER;
    return view(members.save(m));
  }

  @Transactional(readOnly = true)
  public ProjectView get(Long p, Long u) {
    return view(member(p, u));
  }

  @Transactional(readOnly = true)
  public PageView<ProjectView> list(Long u, int page, int size) {
    return PageView.of(members.findByUserId(u, page(page, size, "id", "desc", Set.of("id"))).map(this::view));
  }

  public ProjectView update(Long p, Long u, ProjectInput in) {
    var m = write(p, u);
    manage(m);
    m.project.name = in.name().trim();
    m.project.description = in.description();
    projects.flush();
    return view(m);
  }

  public void delete(Long p, Long u) {
    var m = write(p, u);
    owner(m);
    projects.deleteProjectById(p);
}

  private MemberView memberView(ProjectMember m) {
    return new MemberView(m.user.id, m.user.name, m.role, m.createdAt);
  }

  @Transactional(readOnly = true)
  public List<MemberView> members(Long p, Long u) {
    member(p, u);
    return members.findByProjectId(p).stream().map(this::memberView).toList();
  }

  public MemberView addMember(Long p, Long u, MemberInput in) {
    var actor = write(p, u);
    manage(actor);
    if (in.role() == Role.OWNER || (actor.role == Role.MANAGER && in.role() != Role.MEMBER))
      throw ApiException.forbidden();
    if (members.findByProjectIdAndUserId(p, in.userId()).isPresent())
      throw ApiException.conflict("Already a member");
    var m = new ProjectMember();
    m.project = actor.project;
    m.user = users.findById(in.userId()).orElseThrow(ApiException::missing);
    m.role = in.role();
    return memberView(members.save(m));
  }

  public MemberView changeRole(Long p, Long u, Long target, RoleInput in) {
    owner(write(p, u));
    var m = member(p, target);
    if (m.role == Role.OWNER || in.role() == Role.OWNER)
      throw ApiException.forbidden();
    m.role = in.role();
    return memberView(m);
  }

  public void removeMember(Long p, Long u, Long target) {
    var actor = write(p, u);
    manage(actor);
    var m = member(p, target);
    if (m.role == Role.OWNER || (actor.role == Role.MANAGER && m.role != Role.MEMBER))
      throw ApiException.forbidden();
    members.delete(m);
    members.flush();
  }

  private Task task(Long p, Long t) {
    return tasks.findByIdAndProjectId(t, p).orElseThrow(ApiException::missing);
  }

  private TaskView taskView(Task t) {
    return new TaskView(t.id, t.project.id, t.creator.id, t.title, t.description, t.status, t.priority, t.dueDate,
        assignments.findByTaskId(t.id).stream().map(a -> a.member.user.id).sorted().toList(), t.createdAt, t.updatedAt);
  }

  private void apply(Task t, TaskInput in) {
    t.title = in.title().trim();
    t.description = in.description();
    t.priority = in.priority();
    t.dueDate = in.dueDate();
  }

  public TaskView createTask(Long p, Long u, TaskInput in) {
    var m = write(p, u);
    var t = new Task();
    t.project = m.project;
    t.creator = m.user;
    t.status = Status.TODO;
    apply(t, in);
    return taskView(tasks.save(t));
  }

  @Transactional(readOnly = true)
  public TaskView getTask(Long p, Long u, Long t) {
    member(p, u);
    return taskView(task(p, t));
  }

  @Transactional(readOnly = true)
  public PageView<TaskView> listTasks(Long p, Long u, Status s, Priority q, int page, int size, String sort,
      String direction) {
    member(p, u);
    return PageView.of(tasks
        .search(p, s, q, page(page, size, sort, direction, Set.of("id", "title", "dueDate", "createdAt", "updatedAt")))
        .map(this::taskView));
  }

  public TaskView updateTask(Long p, Long u, Long id, TaskInput in) {
    manage(write(p, u));
    var t = task(p, id);
    apply(t, in);
    tasks.flush();
    return taskView(t);
  }

  public TaskView status(Long p, Long u, Long id, StatusInput in) {
    var m = write(p, u);
    var t = task(p, id);
    if (m.role == Role.MEMBER && !assignments.existsByTaskIdAndMemberUserId(id, u))
      throw ApiException.forbidden();
    t.status = in.status();
    tasks.flush();
    return taskView(t);
  }

  public void deleteTask(Long p, Long u, Long id) {
    manage(write(p, u));
    tasks.delete(task(p, id));
    tasks.flush();
  }

  public TaskView assign(Long p, Long u, Long id, AssignmentInput in) {
    manage(write(p, u));
    var t = task(p, id);
    var targets = new LinkedHashSet<>(in.userIds());
    var eligible = targets.stream().map(target -> member(p, target)).toList();
    for (var m : eligible) {
      if (!assignments.existsByTaskIdAndMemberUserId(id, m.user.id)) {
        var a = new TaskAssignment();
        a.task = t;
        a.member = m;
        assignments.save(a);
      }
    }
    return taskView(t);
  }

  public void unassign(Long p, Long u, Long id, Long target) {
    manage(write(p, u));
    task(p, id);
    assignments.delete(assignments.findByTaskIdAndMemberUserId(id, target).orElseThrow(ApiException::missing));
  }

  @Transactional(readOnly = true)
  public Summary summary(Long p, Long u) {
    member(p, u);
    long total = tasks.countByProjectId(p), done = tasks.countByProjectIdAndStatus(p, Status.DONE);
    return new Summary(total, done, total - done,
        tasks.countByProjectIdAndStatusNotAndDueDateBefore(p, Status.DONE, LocalDate.now(ZoneOffset.UTC)),
        total == 0 ? 0 : 100.0 * done / total);
  }

  static Pageable page(int page, int size, String sort, String direction, Set<String> allowed) {
    if (page < 0 || size < 1 || size > 100 || !allowed.contains(sort)
        || !(direction.equalsIgnoreCase("asc") || direction.equalsIgnoreCase("desc")))
      throw ApiException.bad("Invalid pagination or sorting");
    return PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(direction), sort).and(Sort.by("id")));
  }
}
