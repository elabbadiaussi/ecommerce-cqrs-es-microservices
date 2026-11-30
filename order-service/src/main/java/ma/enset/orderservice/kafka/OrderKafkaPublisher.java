package ma.enset.orderservice.kafka;

import ma.enset.orderservice.commonapi.events.OrderCreatedEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Locale;

/** Publie chaque commande créée dans le topic Kafka "orders" (consommé par analytics-service) */
@Configuration
public class OrderKafkaPublisher {

    public static final String TOPIC = "orders";

    private final KafkaTemplate<String, String> kafkaTemplate;

    public OrderKafkaPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Bean
    public NewTopic ordersTopic() {
        return TopicBuilder.name(TOPIC).partitions(1).replicas(1).build();
    }

    public void publish(OrderCreatedEvent e) {
        String json = String.format(Locale.US,
                "{\"orderId\":\"%s\",\"customerId\":\"%s\",\"total\":%.2f,\"orderDate\":\"%s\"}",
                e.id(), e.customerId(), e.total(), e.orderDate());
        kafkaTemplate.send(TOPIC, e.id(), json);
    }
}
