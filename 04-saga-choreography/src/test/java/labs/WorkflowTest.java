package labs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import static labs.Message.Kind.*;

class WorkflowTest {
    @Test
    void cancelsOnlyAfterInventoryRelease() {
        var reserved = Workflow.observe(new OrderStore.State("PENDING", false, false), RESERVED);
        assertEquals("COMPLETED", Workflow.observe(reserved, PAID).status());
        var releasing = Workflow.observe(reserved, PAYMENT_REJECTED);
        assertTrue(releasing.reserved());
        assertEquals(releasing, Workflow.observe(releasing, PAID));
        assertEquals(new OrderStore.State("CANCELLED", false, false), Workflow.observe(releasing, RELEASED));
    }
}
