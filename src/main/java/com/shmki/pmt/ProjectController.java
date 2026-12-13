package com.shmki.pmt;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import static com.shmki.pmt.Dtos.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/projects")
@io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
public class ProjectController {
  private final ProjectService s;

  public ProjectController(ProjectService s) {
    this.s = s;
  }

  private Long uid(Jwt j) {
    return Long.valueOf(j.getSubject());
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ProjectView create(@AuthenticationPrincipal Jwt j, @Valid @RequestBody ProjectInput in) {
    return s.create(uid(j), in);
  }

  @GetMapping
  public PageView<ProjectView> list(@AuthenticationPrincipal Jwt j, @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return s.list(uid(j), page, size);
  }

  @GetMapping("/{p}")
  public ProjectView get(@AuthenticationPrincipal Jwt j, @PathVariable Long p) {
    return s.get(p, uid(j));
  }

  @PutMapping("/{p}")
  public ProjectView update(@AuthenticationPrincipal Jwt j, @PathVariable Long p, @Valid @RequestBody ProjectInput in) {
    return s.update(p, uid(j), in);
  }

  @DeleteMapping("/{p}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@AuthenticationPrincipal Jwt j, @PathVariable Long p) {
    s.delete(p, uid(j));
  }

  @GetMapping("/{p}/members")
  public List<MemberView> members(@AuthenticationPrincipal Jwt j, @PathVariable Long p) {
    return s.members(p, uid(j));
  }

  @PostMapping("/{p}/members")
  @ResponseStatus(HttpStatus.CREATED)
  public MemberView add(@AuthenticationPrincipal Jwt j, @PathVariable Long p, @Valid @RequestBody MemberInput in) {
    return s.addMember(p, uid(j), in);
  }

  @PatchMapping("/{p}/members/{u}")
  public MemberView role(@AuthenticationPrincipal Jwt j, @PathVariable Long p, @PathVariable Long u,
      @Valid @RequestBody RoleInput in) {
    return s.changeRole(p, uid(j), u, in);
  }

  @DeleteMapping("/{p}/members/{u}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void remove(@AuthenticationPrincipal Jwt j, @PathVariable Long p, @PathVariable Long u) {
    s.removeMember(p, uid(j), u);
  }

  @GetMapping("/{p}/summary")
  public Summary summary(@AuthenticationPrincipal Jwt j, @PathVariable Long p) {
    return s.summary(p, uid(j));
  }
}
