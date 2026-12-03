# Opt-in demonstration operations dataset

The development generator is disabled by default and never deletes records. It creates eight asset types, six fictional partners, 18 dispatches, 12 return records, damaged returns, two write-offs, three overdue recovery cases, follow-ups, and idempotent deadline-monitoring notifications.

It uses `DEMO-SAMPLE-2026-V2` as a persistent marker in the append-only inventory movement ledger. If that marker exists, it exits without adding anything. Existing assets, partners, users, transactions, and the 40-crate user dispatch remain untouched.

Run with:

```bash
mvn -pl backend spring-boot:run -Dspring-boot.run.arguments="--app.demo-data.generate=true"
```

The generator obtains stock through the existing administrator inventory-adjustment service and creates dispatches, returns, write-offs, recovery follow-ups, and notifications through the business service. `DemoOperationsGeneratorTest` checks idempotency, non-negative balances, dispatch settlement limits, foreign relationships, notification uniqueness, and analytics presence.
