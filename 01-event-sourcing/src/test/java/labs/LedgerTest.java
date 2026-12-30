package labs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.server.ResponseStatusException;
import static labs.LedgerApplication.*;

class LedgerTest {
    @Test
    void replaysAndRejectsOverdrawnOrStaleCommands() {
        var first = decide(List.of(), new Command(0, new BigDecimal("100")));
        var second = decide(List.of(first), new Command(1, new BigDecimal("-40")));
        assertEquals(new BigDecimal("60"), replay(List.of(first, second)));
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> decide(List.of(first), new Command(0, BigDecimal.ONE))).getStatusCode().value());
        assertEquals(400, assertThrows(ResponseStatusException.class,
                () -> decide(List.of(first), new Command(1, new BigDecimal("-101")))).getStatusCode().value());
    }
}
