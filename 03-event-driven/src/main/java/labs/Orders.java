package labs;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@ConditionalOnProperty(name = "lab.role", havingValue = "orders")
class Orders {
    private final OrderStore store;
    private final Outbox outbox;
    private final Workflow workflow;

    Orders(OrderStore store, Outbox outbox, Workflow workflow) {
        this.store = store;
        this.outbox = outbox;
        this.workflow = workflow;
    }

    @PostMapping("/orders/{id}")
    @Transactional
    public OrderStore.State start(@PathVariable String id,
            @RequestParam(defaultValue = "none") String fail) {
        if (id.isBlank() || id.length() > 100 || !java.util.Set.of("none", "inventory").contains(fail)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid ID or failure trigger");
        }

        if (store.open(id, "PENDING", fail)) {
            outbox.enqueue(id, Message.create(id, Message.Kind.PLACED, fail, workflow.delayMillis()));
        }
        return store.find(id);
    }

    @GetMapping("/status")
    public java.util.Map<String, java.util.List<String>> status() {
        return workflow.status();
    }

    @PostMapping("/delay/{ms}")
    public void delay(@PathVariable long ms) {
        workflow.delay(Math.max(0, Math.min(ms, 10000)));
    }

}
