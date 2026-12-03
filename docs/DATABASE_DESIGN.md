# Database design

Core tables are `users`, `asset_type`, `partner`, `dispatch`, `return_record`, `inventory_movement`, `recovery_case`, `recovery_follow_up`, `notification`, and `write_off`. Foreign keys are produced by JPA `@ManyToOne`/`@OneToOne` mappings. Dispatch reference and user email are unique; notification has a `(dispatch_id, notificationType)` uniqueness constraint preventing duplicate scheduled events.

```mermaid
erDiagram
 USER ||--o{ DISPATCH : creates
 ASSET_TYPE ||--o{ DISPATCH : dispatched_as
 PARTNER ||--o{ DISPATCH : receives
 DISPATCH ||--o{ RETURN_RECORD : has
 DISPATCH ||--o| RECOVERY_CASE : has
 RECOVERY_CASE ||--o{ RECOVERY_FOLLOW_UP : contains
 DISPATCH ||--o{ WRITE_OFF : resolves
 ASSET_TYPE ||--o{ INVENTORY_MOVEMENT : audited_by
 DISPATCH ||--o{ NOTIFICATION : generates
```

The append-only movement ledger is the balance source of truth. All amounts are non-negative integer quantities; replacement value is `BigDecimal`/PostgreSQL numeric.
