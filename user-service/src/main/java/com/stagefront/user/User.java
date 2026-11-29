package com.stagefront.user;
import jakarta.persistence.*;
@Entity
@Table(name="app_users")
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(unique=true, nullable=false) private String username;
 @Column(nullable=false) private String password;
 public Long getId(){return id;} public String getUsername(){return username;} public String getPassword(){return password;}
 public void setUsername(String v){username=v;} public void setPassword(String v){password=v;}
}
