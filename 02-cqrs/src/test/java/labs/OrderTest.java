package labs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.web.server.ResponseStatusException;

class OrderTest {
    @Test
    void requiresIdentityProductAndPositiveQuantity() {
        assertDoesNotThrow(() -> new Order("o1", "phone", 1).validate());
        assertThrows(ResponseStatusException.class, () -> new Order("", "phone", 1).validate());
        assertThrows(ResponseStatusException.class, () -> new Order("o1", "phone", 0).validate());
    }
}
