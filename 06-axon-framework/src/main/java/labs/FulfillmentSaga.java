package labs;

import static labs.Protocol.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.modelling.saga.EndSaga;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.spring.stereotype.Saga;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Saga
@ProcessingGroup("fulfillment")
@ConditionalOnProperty(name = "lab.role", havingValue = "saga")
public class FulfillmentSaga {
    @JsonProperty
    private boolean fail;

    @Autowired
    private transient CommandOutbox outbox;

    @StartSaga
    @SagaEventHandler(associationProperty = "orderId")
    public void on(FulfillmentRequested event) {
        fail = event.fail();
        outbox.enqueue(event.orderId(), "RESERVE");
    }

    @SagaEventHandler(associationProperty = "orderId")
    public void on(Reserved event) {
        outbox.enqueue(event.orderId(), fail ? "RELEASE" : "CONFIRM");
    }

    @SagaEventHandler(associationProperty = "orderId")
    public void on(Released event) {
        outbox.enqueue(event.orderId(), "CANCEL");
    }

    @EndSaga
    @SagaEventHandler(associationProperty = "orderId")
    public void on(Confirmed event) {}

    @EndSaga
    @SagaEventHandler(associationProperty = "orderId")
    public void on(Cancelled event) {}
}
