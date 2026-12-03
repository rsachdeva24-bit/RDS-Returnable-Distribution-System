package com.returnableassets.domain; import jakarta.persistence.*; import java.time.*;
@Entity public class WriteOff { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @ManyToOne(optional=false) public Dispatch dispatch; public int quantity; @Column(length=1000) public String reason; @ManyToOne(optional=false) public User approvedBy; public Instant approvedAt=Instant.now(); }
