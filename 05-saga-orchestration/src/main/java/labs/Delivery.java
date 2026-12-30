package labs;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Component
class Delivery {
    private final JsonMapper json;
    private final OrderStore store;
    private final Workflow workflow;

    Delivery(JsonMapper json, OrderStore store, Workflow workflow) {
        this.json = json;
        this.store = store;
        this.workflow = workflow;
    }

    @KafkaListener(topics = "${lab.topic}", groupId = "${lab.topic}.${lab.role}")
    @Transactional(rollbackFor = Exception.class)
    public void receive(String payload) throws InterruptedException {
        var message = json.readValue(payload, Message.class);
        if (store.accept(message)) {
            workflow.handle(message);
        }
    }
}
