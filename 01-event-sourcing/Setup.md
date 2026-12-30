# Local setup

1. Install JDK 21, Maven 3.9 and Docker Desktop with Compose v2. Run one lab at a time on a 16 GB Mac. Images are resolved for the host architecture.
2. From this directory, run `mvn clean package`.
3. Run `docker compose up -d --build`. Use `docker compose ps` to check service status.
4. Poll `curl -fsS http://localhost:20111/health` until the API replies. Inspect pending ledger records with `docker compose exec postgres psql -U lab -d ledger -c "select sequence,aggregate_id,sent_at from outbox order by sequence"`.
5. Import `postman.json` and run **Health and new IDs**. Follow [Scenarios.md](Scenarios.md) for expected results and failure controls.
6. Run `mvn -Pintegration verify` against the running stack. This runs unit tests and the HTTP integration suite. The suite uses unique IDs for each run.
7. Run `docker compose down` to stop the lab and retain state. Use `docker compose down -v` only when you intend to delete this lab's data.

The application ports are bound to localhost. Compose sets the role and dependency addresses for each process. To deploy one role after packaging, use `docker compose up -d --build SERVICE` with a service name from `docker compose config --services`.
