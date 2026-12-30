package labs;

import static labs.Protocol.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@ConditionalOnProperty(name = "lab.role", havingValue = "api")
class Api {
    private final CommandGateway commands;
    private final QueryGateway queries;

    Api(CommandGateway commands, QueryGateway queries) {
        this.commands = commands;
        this.queries = queries;
    }

    @PostMapping("/orders/{id}")
    public void create(@PathVariable String id) {
        await(commands.send(new Create(key(id))));
    }

    @PostMapping("/orders/{id}/confirm")
    public void confirm(@PathVariable String id) {
        await(commands.send(new Confirm(key(id))));
    }

    @PostMapping("/orders/{id}/fulfill")
    public void fulfill(@PathVariable String id, @RequestParam(defaultValue = "false") boolean fail) {
        await(commands.send(new Fulfill(key(id), fail)));
    }

    @GetMapping("/orders/{id}")
    public String find(@PathVariable String id) {
        return await(queries.query(new Find(key(id)), String.class));
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("role", "api");
    }

    private static String key(String id) {
        if (id.isBlank() || id.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid order ID");
        }
        return orderKey(id);
    }

    private static <T> T await(CompletableFuture<T> result) {
        try {
            return result.get(8, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Request interrupted", e);
        } catch (ExecutionException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Axon handler rejected the request", e);
        } catch (TimeoutException e) {
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Axon handler timed out", e);
        }
    }
}
