package labs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import static labs.Message.Kind.*;

class WorkflowTest {
    @Test
    void shippingRejectionCompensatesInReverseOrder() {
        var refund = Workflow.next("PAID", SHIPPING_REJECTED);
        assertEquals(REFUND, refund.command());
        assertNull(Workflow.next(refund.state().status(), RELEASED));
        var release = Workflow.next(refund.state().status(), REFUNDED);
        assertEquals(RELEASE, release.command());
        assertEquals(new OrderStore.State("COMPENSATED", false, false),
                Workflow.next(release.state().status(), RELEASED).state());
    }
}
