package com.returnableassets.domain;
import jakarta.persistence.*; import java.time.*; import static com.returnableassets.domain.Enums.*;
@Entity @Table(name="users") public class User { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @Column(nullable=false) public String fullName; @Column(unique=true,nullable=false) public String email; @Column(nullable=false) public String passwordHash; @Enumerated(EnumType.STRING) public Role role; public boolean active=true; public Instant createdAt=Instant.now(); }
