package labs;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.*;
import org.axonframework.spring.stereotype.Aggregate;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.*;
import org.springframework.stereotype.Component;
@SpringBootApplication @RestController
public class App {
 public static void main(String[] a){SpringApplication.run(App.class,a);}
 public record Create(String id){}
 public record Confirm(@TargetAggregateIdentifier String id){}
 public record Created(String id){}
 public record Confirmed(String id){}
 public record Find(String id){}
 private final CommandGateway commands;private final QueryGateway queries;
 App(CommandGateway commands,QueryGateway queries){this.commands=commands;this.queries=queries;}
 @PostMapping("/orders/{id}") void create(@PathVariable String id){commands.sendAndWait(new Create(id));}
 @PostMapping("/orders/{id}/confirm") void confirm(@PathVariable String id){commands.sendAndWait(new Confirm(id));}
 @GetMapping("/orders/{id}") String find(@PathVariable String id){return queries.query(new Find(id),String.class).join();}
 @Aggregate public static class Order {
 @AggregateIdentifier private String id;private boolean confirmed;
 protected Order(){}
 @CommandHandler public Order(Create c){AggregateLifecycle.apply(new Created(c.id()));}
 @CommandHandler public void confirm(Confirm c){if(confirmed)throw new IllegalStateException("Already confirmed");AggregateLifecycle.apply(new Confirmed(id));}
 @EventSourcingHandler public void on(Created e){id=e.id();}
 @EventSourcingHandler public void on(Confirmed e){confirmed=true;}
 }
 @Component public static class Projection {
 private final Map<String,String> orders=new ConcurrentHashMap<>();
 @EventHandler public void on(Created e){orders.put(e.id(),"CREATED");}
 @EventHandler public void on(Confirmed e){orders.put(e.id(),"CONFIRMED");}
 @QueryHandler public String find(Find q){return orders.getOrDefault(q.id(),"UNKNOWN");}
 }
}