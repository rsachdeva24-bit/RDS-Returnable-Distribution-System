package com.returnableassets.domain;
import jakarta.persistence.*; import java.math.*; import java.time.*;
@Entity public class AssetType { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @Column(unique=true,nullable=false) public String name; public String description; public String unitOfMeasure; public String gasType; public String specification; public String nominalCapacity; @Column(precision=19,scale=2) public BigDecimal replacementValue; public boolean active=true; public Instant createdAt=Instant.now(); @Version public long version; }
