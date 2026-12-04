package com.returnableassets.domain;
import jakarta.persistence.*; import java.time.*; import static com.returnableassets.domain.Enums.*;
@Entity public class Partner { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @Column(nullable=false) public String name; @Enumerated(EnumType.STRING) public PartnerType partnerType; @Enumerated(EnumType.STRING) public Industry industry; public String contactPerson,phone,email; @Column(length=1000) public String address; public boolean active=true; public Instant createdAt=Instant.now(); }
