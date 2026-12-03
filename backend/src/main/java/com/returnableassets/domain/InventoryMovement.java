package com.returnableassets.domain;
import jakarta.persistence.*; import java.time.*; import static com.returnableassets.domain.Enums.*;
@Entity @Table(indexes=@Index(columnList="assetType_id")) public class InventoryMovement { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @ManyToOne(optional=false) public AssetType assetType; @Enumerated(EnumType.STRING) public Movement movementType; public int quantity; public String relatedReference; @ManyToOne public User performedBy; public String reason; public Instant timestamp=Instant.now(); }
