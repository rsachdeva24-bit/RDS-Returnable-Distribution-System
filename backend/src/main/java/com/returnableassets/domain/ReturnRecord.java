package com.returnableassets.domain;
import jakarta.persistence.*; import java.time.*;
@Entity public class ReturnRecord { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @ManyToOne(optional=false) public Dispatch dispatch; public LocalDate returnDate; public int usableQuantity,damagedQuantity; @ManyToOne(optional=false) public User recordedBy; @Column(length=2000) public String notes; public Instant createdAt=Instant.now(); }
