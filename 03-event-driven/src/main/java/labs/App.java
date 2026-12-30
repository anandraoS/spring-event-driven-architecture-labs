package labs;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.annotation.KafkaListener;
@SpringBootApplication @RestController
public class App {
 public static void main(String[] a){SpringApplication.run(App.class,a);}
 private final KafkaTemplate<String,String> kafka;
 private final Set<String> inventory=ConcurrentHashMap.newKeySet(), notifications=ConcurrentHashMap.newKeySet();
 private volatile long delay=0;
 App(KafkaTemplate<String,String> kafka){this.kafka=kafka;}
 @PostMapping("/orders/{id}") void order(@PathVariable String id)throws Exception{kafka.send("lab.orders",id,id).get(10,TimeUnit.SECONDS);}
 @KafkaListener(topics="lab.orders",groupId="inventory") void inventory(String id)throws InterruptedException{Thread.sleep(delay);inventory.add(id);}
 @KafkaListener(topics="lab.orders",groupId="notifications") void notify(String id){notifications.add(id);}
 @GetMapping("/status") Map<String,Object> status(){return Map.of("inventory",inventory,"notifications",notifications);}
 @PostMapping("/delay/{ms}") void delay(@PathVariable long ms){delay=Math.max(0,Math.min(ms,10000));}
}