package com.returnableassets.domain; import jakarta.persistence.*; import java.time.*;
@Entity public class RecoveryFollowUp { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @ManyToOne(optional=false) public RecoveryCase recoveryCase; @ManyToOne(optional=false) public User performedBy; @Column(length=2000) public String note; public Instant timestamp=Instant.now(); }
