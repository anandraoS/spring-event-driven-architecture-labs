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
 private final KafkaTemplate<String,String> bus;
 private final Set<String> reserved=ConcurrentHashMap.newKeySet(), paid=ConcurrentHashMap.newKeySet();
 private final Map<String,String> state=new ConcurrentHashMap<>();
 App(KafkaTemplate<String,String> bus){this.bus=bus;}
 void send(String topic,String id)throws Exception{bus.send(topic,id,id).get(10,TimeUnit.SECONDS);}
 @PostMapping("/orders/{id}") void start(@PathVariable String id)throws Exception{state.putIfAbsent(id,"PENDING");send("ch.order",id);}
 @KafkaListener(topics="ch.order",groupId="ch-inventory") void reserve(String id)throws Exception{reserved.add(id);send("ch.reserved",id);}
 @KafkaListener(topics="ch.reserved",groupId="ch-payment") void pay(String id)throws Exception{if(id.startsWith("fail"))send("ch.failed",id);else{paid.add(id);send("ch.paid",id);}}
 @KafkaListener(topics="ch.failed",groupId="ch-compensation") void release(String id){reserved.remove(id);state.put(id,"CANCELLED");}
 @KafkaListener(topics="ch.paid",groupId="ch-completion") void complete(String id){state.put(id,"COMPLETED");}
 @GetMapping("/orders/{id}") Map<String,Object> status(@PathVariable String id){return Map.of("status",state.getOrDefault(id,"UNKNOWN"),"reserved",reserved.contains(id),"paid",paid.contains(id));}
}