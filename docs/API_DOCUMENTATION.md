# API documentation

All routes use `/api`; after `POST /auth/login` clients send `Authorization: Bearer <token>`.

| Method | Route | Purpose |
|---|---|---|
| POST | `/auth/login` | email/password, returns token |
| GET/POST | `/assets` | list/create asset (create admin) |
| POST | `/assets/{id}/adjust?quantity=&reason=` | admin stock adjustment |
| GET/POST | `/partners` | list/create partners |
| GET/POST | `/dispatches` | list/create dispatch |
| POST | `/dispatches/{id}/returns` | partial/full return |
| POST | `/dispatches/{id}/follow-ups` | recovery note |
| POST | `/dispatches/{id}/write-off` | administrator loss approval |
| GET | `/dashboard` | derived operational metrics |
| GET | `/notifications` | notification centre |
| POST | `/monitor/run` | administrator test trigger |

Invalid input and authorization errors return HTTP 400 with `{"error":"message"}`. The service does not expose stack traces.
