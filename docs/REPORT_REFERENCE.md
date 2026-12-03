# Report reference

OOP: JPA entity classes encapsulate persistence data; `ApplicationService` centralizes domain operations; Spring Data repository interfaces provide persistence abstraction. Collections/streams produce dashboard inventory and overdue aggregates. Validation throws clear `IllegalArgumentException`/`SecurityException`, translated centrally by `ApiController`. JPA/Hibernate connects to PostgreSQL through JDBC. `DeadlineMonitoringScheduler` uses Spring scheduling.

Key source files: `repository/ApplicationService.java` (accounting operations), `controller/ApiController.java` (REST boundary), `scheduler/DeadlineMonitoringScheduler.java` (monitoring), and `desktop/DesktopApplication.java` (native UI).
