package com.stagefront.user;
import java.util.Map;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@RestController
@RequestMapping("/users")
public class AuthController {
 private final UserRepository repo;
 private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
 private final SecretKey key;
 public AuthController(UserRepository repo, @Value("${jwt.secret:StageFrontDemoSecretKey-ChangeThisBeforeProduction-2026}") String secret) {
  this.repo=repo; this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
 }
 @PostMapping("/register") public ResponseEntity<?> register(@RequestBody Map<String,String> body) {
  String username=body.get("username"), password=body.get("password");
  if(username==null || username.isBlank() || password==null || password.length()<6) return ResponseEntity.badRequest().body(Map.of("error","username is required and password must contain at least 6 characters"));
  if(repo.findByUsername(username).isPresent()) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","username already exists"));
  User u=new User(); u.setUsername(username); u.setPassword(encoder.encode(password)); repo.save(u);
  return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","User registered successfully","username",username));
 }
 @PostMapping("/login") public ResponseEntity<?> login(@RequestBody Map<String,String> body) {
  String username=body.get("username"), password=body.get("password");
  User user=username==null?null:repo.findByUsername(username).orElse(null);
  if(user==null || password==null || !encoder.matches(password,user.getPassword())) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","Invalid username or password"));
  String token=Jwts.builder().subject(username).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+3600000)).signWith(key).compact();
  return ResponseEntity.ok(Map.of("token",token,"tokenType","Bearer","expiresInSeconds",3600));
 }
}
