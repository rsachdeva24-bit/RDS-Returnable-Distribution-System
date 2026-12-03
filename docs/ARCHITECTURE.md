# Architecture
`desktop` is a JavaFX application with an asynchronous `java.net.http.HttpClient`. It sends JSON over localhost to the `backend` Spring Boot application. Spring MVC controllers call `ApplicationService`, which performs transactions and calls Spring Data JPA repositories. Hibernate/JPA uses JDBC to PostgreSQL.

```mermaid
flowchart LR
  FX[JavaFX desktop] -->|HTTP JSON bearer token| API[Spring controllers]
  API --> S[ApplicationService]
  S --> JPA[Spring Data JPA / Hibernate]
  JPA --> DB[(PostgreSQL)]
  SCH[Scheduled deadline monitor] --> S
```

`ApplicationService` is the inventory domain service; repository interfaces abstract persistence. `DeadlineMonitoringScheduler` runs daily and the administrator endpoint permits a local demo run.
