# Success and failure scenarios

Use fresh IDs or run the collection’s **Health and new IDs** request first. Poll status for asynchronous results.

1. Pause the projection, create a new order and GET its query URL. Expect 404. Rebuild while paused and query again for 200.
2. Resume consumption and create another order. Poll its query URL for 200.
3. Repeat a command with an existing ID. Expect 409 and one write row. Submit quantity 0. Expect 400.
4. Stop MongoDB, place another order, wait for exhausted projection retries, then restore MongoDB. Inspect the DLT and run rebuild to restore the missing document.
