package com.stagefront.gateway;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.*;
import org.springframework.core.Ordered;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {
 private final SecretKey key;
 public JwtAuthFilter(@Value("${jwt.secret}") String secret){ this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); }
 @Override public int getOrder(){return -1;}
 @Override public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain){
  String path=exchange.getRequest().getURI().getPath();
  if(path.equals("/users/register") || path.equals("/users/login") || path.equals("/actuator/health")) return chain.filter(exchange);
  String auth=exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
  if(auth==null || !auth.startsWith("Bearer ")) return unauthorized(exchange,"Missing bearer token");
  try {
   String username=Jwts.parser().verifyWith(key).build().parseSignedClaims(auth.substring(7)).getPayload().getSubject();
   ServerWebExchange updated=exchange.mutate().request(r->r.headers(h->h.set("X-Authenticated-User",username))).build();
   return chain.filter(updated);
  } catch(Exception ex){return unauthorized(exchange,"Invalid or expired token");}
 }
 private Mono<Void> unauthorized(ServerWebExchange exchange,String message){
  var response=exchange.getResponse(); response.setStatusCode(HttpStatus.UNAUTHORIZED);
  response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
  byte[] bytes=("{\"error\":\""+message+"\"}").getBytes(StandardCharsets.UTF_8);
  return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
 }
}
