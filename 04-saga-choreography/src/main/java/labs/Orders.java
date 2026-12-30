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

    Orders(OrderStore store, Outbox outbox) {
        this.store = store;
        this.outbox = outbox;
    }

    @PostMapping("/orders/{id}")
    @Transactional
    public OrderStore.State start(@PathVariable String id,
            @RequestParam(defaultValue = "none") String fail) {
        if (id.isBlank() || id.length() > 100 || !java.util.Set.of("none", "payment").contains(fail)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid ID or failure trigger");
        }
        if (id.startsWith("fail")) {
            fail = "payment";
        }

        if (store.open(id, "PENDING", fail)) {
            outbox.enqueue(id, Message.create(id, Message.Kind.PLACED, fail));
        }
        return store.find(id);
    }

    @GetMapping("/orders/{id}")
    public OrderStore.State status(@PathVariable String id) {
        return store.find(id);
    }

}
