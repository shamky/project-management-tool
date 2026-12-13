package com.shmki.pmt;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import static com.shmki.pmt.Dtos.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AuthController {
  private final AuthService service;

  public AuthController(AuthService service) {
    this.service = service;
  }

  @PostMapping("/auth/register")
  @ResponseStatus(HttpStatus.CREATED)
  public UserView register(@Valid @RequestBody Register in) {
    return service.register(in);
  }

  @PostMapping("/auth/login")
  public Token login(@Valid @RequestBody Login in) {
    return service.login(in);
  }

  @GetMapping("/users/me")
  @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
  public UserView me(@AuthenticationPrincipal Jwt jwt) {
    return service.me(Long.valueOf(jwt.getSubject()));
  }

  @GetMapping("/health")
  public Map<String, String> health() {
    return Map.of("status", "UP");
  }
}
