package labs;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@SpringBootApplication @RestController
public class App {
 public static void main(String[] a){SpringApplication.run(App.class,a);}
 private final Set<String> reserved=ConcurrentHashMap.newKeySet(), paid=ConcurrentHashMap.newKeySet();
 private final Map<String,String> state=new ConcurrentHashMap<>();
 @PostMapping("/orders/{id}") synchronized Map<String,Object> start(@PathVariable String id,@RequestParam(defaultValue="none") String fail){
 if(state.containsKey(id))return status(id);
 state.put(id,"STARTED");
 try{if(fail.equals("inventory"))throw new IllegalStateException();reserved.add(id);state.put(id,"RESERVED");
 if(fail.equals("payment"))throw new IllegalStateException();paid.add(id);state.put(id,"PAID");
 if(fail.equals("shipping"))throw new IllegalStateException();state.put(id,"COMPLETED");}
 catch(IllegalStateException e){paid.remove(id);reserved.remove(id);state.put(id,"COMPENSATED");}return status(id);}
 @GetMapping("/orders/{id}") Map<String,Object> status(@PathVariable String id){return Map.of("status",state.getOrDefault(id,"UNKNOWN"),"reserved",reserved.contains(id),"paid",paid.contains(id));}
}