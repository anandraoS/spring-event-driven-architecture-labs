package labs;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DuplicateKeyException;

@SpringBootApplication
@RestController
@RequestMapping("/accounts")
public class LedgerApplication {
    private final JdbcTemplate db;
    public LedgerApplication(JdbcTemplate db){this.db=db;}
    public static void main(String[] args){SpringApplication.run(LedgerApplication.class,args);}
    record Event(long version, BigDecimal amount){}
    record Command(long expectedVersion, BigDecimal amount){}
    @GetMapping("/{id}/events")
    public List<Event> events(@PathVariable String id){
        return db.query("select version,amount from ledger_event where account_id=? order by version",(rs,n)->new Event(rs.getLong(1),rs.getBigDecimal(2)),id);
    }
    @GetMapping("/{id}")
    public Map<String,Object> balance(@PathVariable String id){
        var history=events(id);
        return Map.of("version",history.size(),"balance",history.stream().map(Event::amount).reduce(BigDecimal.ZERO,BigDecimal::add));
    }
    @PostMapping("/{id}/events")
    public Event append(@PathVariable String id,@RequestBody Command command){
        var history=events(id);
        if(command.expectedVersion()!=history.size()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Stale version");
        if(command.amount()==null || command.amount().signum()==0 || command.amount().scale()>2) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid amount");
        var balance=history.stream().map(Event::amount).reduce(BigDecimal.ZERO,BigDecimal::add);
        if(balance.add(command.amount()).signum()<0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Insufficient funds");
        long next=command.expectedVersion()+1;
        try{db.update("insert into ledger_event(account_id,version,amount) values (?,?,?)",id,next,command.amount());}
        catch(DuplicateKeyException e){throw new ResponseStatusException(HttpStatus.CONFLICT,"Concurrent append");}
        return new Event(next,command.amount());
    }
}