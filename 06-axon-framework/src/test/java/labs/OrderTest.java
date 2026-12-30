package labs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import static labs.Protocol.*;
import org.axonframework.test.aggregate.AggregateTestFixture;

class OrderTest {
    @Test
    void duplicateFulfillmentDoesNotChangeAnActiveSagaDecision() {
        var fixture = new AggregateTestFixture<>(Order.class);
        fixture.given(new Created("order:o1"), new FulfillmentRequested("order:o1", true))
                .when(new Fulfill("order:o1", false))
                .expectSuccessfulHandlerExecution()
                .expectNoEvents();
    }

    @Test
    void recordsCancellationAfterCompensation() {
        var fixture = new AggregateTestFixture<>(Order.class);
        fixture.given(new Created("order:o1"), new FulfillmentRequested("order:o1", true))
                .when(new Finish("order:o1", true))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new Cancelled("order:o1"));
    }
}
