package ma.enset.analyticsservice.streams;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import java.time.Duration;
import java.util.Locale;

/**
 * Real-time analytics : nombre et montant total des commandes
 * sur des fenêtres temporelles de 5 secondes (tumbling windows).
 *
 *   orders (JSON)  -->  [window 5s : count + sum(total)]  -->  orders-stats (JSON)
 */
@Configuration
public class OrderStreamsTopology {

    public static final String INPUT_TOPIC = "orders";
    public static final String OUTPUT_TOPIC = "orders-stats";

    private final ObjectMapper mapper = new ObjectMapper();
    private final StatsStore statsStore;

    public OrderStreamsTopology(StatsStore statsStore) {
        this.statsStore = statsStore;
    }

    @Bean
    public NewTopic ordersTopic() {
        return TopicBuilder.name(INPUT_TOPIC).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic ordersStatsTopic() {
        return TopicBuilder.name(OUTPUT_TOPIC).partitions(1).replicas(1).build();
    }

    @Bean
    public KStream<String, String> ordersStream(StreamsBuilder builder) {
        KStream<String, String> orders = builder.stream(INPUT_TOPIC, Consumed.with(Serdes.String(), Serdes.String()));

        orders
                // une seule clé -> agrégation globale de toutes les commandes
                .map((key, json) -> KeyValue.pair("ALL", extractTotal(json)))
                .groupByKey(Grouped.with(Serdes.String(), Serdes.Double()))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(5)))
                // accumulateur "count;total"
                .aggregate(() -> "0;0.0",
                        (key, total, acc) -> {
                            String[] p = acc.split(";");
                            long count = Long.parseLong(p[0]) + 1;
                            double sum = Double.parseDouble(p[1]) + total;
                            return count + ";" + sum;
                        },
                        Materialized.with(Serdes.String(), Serdes.String()))
                .toStream()
                .map((windowedKey, acc) -> {
                    String[] p = acc.split(";");
                    WindowStats stats = new WindowStats(
                            windowedKey.window().start(), windowedKey.window().end(),
                            Long.parseLong(p[0]), Math.round(Double.parseDouble(p[1]) * 100.0) / 100.0);
                    statsStore.update(stats);
                    String json = String.format(Locale.US,
                            "{\"windowStart\":%d,\"windowEnd\":%d,\"count\":%d,\"total\":%.2f}",
                            stats.windowStart(), stats.windowEnd(), stats.count(), stats.total());
                    return KeyValue.pair(windowedKey.key(), json);
                })
                .to(OUTPUT_TOPIC, Produced.with(Serdes.String(), Serdes.String()));

        return orders;
    }

    private double extractTotal(String json) {
        try {
            JsonNode node = mapper.readTree(json);
            return node.path("total").asDouble(0);
        } catch (Exception e) {
            return 0;
        }
    }
}
