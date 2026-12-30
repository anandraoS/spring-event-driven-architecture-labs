package labs;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
class Topics {
    @Bean
    NewTopic events(@Value("${lab.topic}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

}
