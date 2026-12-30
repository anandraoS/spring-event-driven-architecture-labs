package labs;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.*;
@SpringBootApplication @EnableScheduling @RestController
public class App {
 public static void main(String[] a){SpringApplication.run(App.class,a);}
 record Order(String id,String product,int quantity){}
 private final Map<String,Order> writes=new ConcurrentHashMap<>(), reads=new ConcurrentHashMap<>();
 private volatile boolean paused=false;
 @PostMapping("/commands/orders") Order create(@RequestBody Order o){
 if(o.id()==null||o.product()==null||o.quantity()<1)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
 if(writes.putIfAbsent(o.id(),o)!=null)throw new ResponseStatusException(HttpStatus.CONFLICT);return o;}
 @GetMapping("/queries/orders/{id}") Order read(@PathVariable String id){var o=reads.get(id);if(o==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND);return o;}
 @PostMapping("/projection/pause/{value}") void pause(@PathVariable boolean value){paused=value;}
 @Scheduled(fixedDelay=2000) void project(){if(!paused)reads.putAll(writes);}
 @PostMapping("/projection/rebuild") void rebuild(){reads.clear();project();}
}