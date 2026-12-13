package com.shmki.pmt;

import java.time.*;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.http.HttpStatus;
import static com.shmki.pmt.Dtos.*;

@Service
public class AuthService {
  private final UserRepository users;
  private final PasswordEncoder passwords;
  private final JwtEncoder jwt;

  public AuthService(UserRepository users, PasswordEncoder passwords, JwtEncoder jwt) {
    this.users = users;
    this.passwords = passwords;
    this.jwt = jwt;
  }

  @Transactional
  public UserView register(Register in) {
    String email = in.email().trim().toLowerCase(Locale.ROOT);
    if (users.existsByEmail(email))
      throw ApiException.conflict("Email already registered");
    if (in.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
      throw ApiException.bad("Password exceeds 72 UTF-8 bytes");
    User u = new User();
    u.name = in.name().trim();
    u.email = email;
    u.passwordHash = passwords.encode(in.password());
    return view(users.save(u));
  }

  @Transactional(readOnly = true)
  public Token login(Login in) {
    var u = users.findByEmail(in.email().trim().toLowerCase(Locale.ROOT)).orElseThrow(AuthService::invalid);
    if (in.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
        || !passwords.matches(in.password(), u.passwordHash))
      throw invalid();
    Instant now = Instant.now();
    var claims = JwtClaimsSet.builder().issuer("pmt").subject(u.id.toString()).issuedAt(now)
        .expiresAt(now.plusSeconds(900)).build();
    return new Token(
        jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue(),
        "Bearer", 900);
  }

  static ApiException invalid() {
    return new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
  }

  @Transactional(readOnly = true)
  public UserView me(Long id) {
    return view(users.findById(id).orElseThrow(AuthService::invalid));
  }

  private UserView view(User u) {
    return new UserView(u.id, u.name, u.email);
  }
}
