# Event sourcing: bank ledger

Start PostgreSQL: `docker compose up -d`. Start application: `mvn spring-boot:run` (Java 21).

Append deposit:
```sh
curl -H 'Content-Type: application/json' -d '{"expectedVersion":0,"amount":100}' http://localhost:20111/accounts/a1/events
curl http://localhost:20111/accounts/a1
curl http://localhost:20111/accounts/a1/events
```

Append withdrawal with expectedVersion 1 and amount -40. Balance becomes 60. Repeat the same version to trigger HTTP 409. Try withdrawing 100 with version 2 to trigger HTTP 400. Restart the application and query the balance to demonstrate replay from PostgreSQL.

Architecture: REST command -> validate replayed state -> append immutable event; REST query -> ordered event stream -> reconstructed balance. The unique account/version key prevents concurrent writers from appending the same version.

Limitations: introductory implementation; no snapshots, event schema evolution, idempotency keys or automated integration tests yet. Not production banking software.