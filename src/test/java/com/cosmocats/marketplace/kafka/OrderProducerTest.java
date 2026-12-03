package com.cosmocats.marketplace.kafka;

import com.cosmocats.marketplace.kafka.avro.OrderPlaced;
import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Schema Registry у тесті підміняється in-memory реалізацією через схему "mock://".
 */
@SpringBootTest(
        classes = {KafkaAutoConfiguration.class, KafkaTopicConfig.class, OrderProducer.class},
        properties = {
                "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
                "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
                "spring.kafka.producer.value-serializer=io.confluent.kafka.serializers.KafkaAvroSerializer",
                "spring.kafka.properties.schema.registry.url=mock://producer-test"
        })
@EmbeddedKafka(partitions = 1, topics = KafkaTopicConfig.ORDER_PLACED_TOPIC)
class OrderProducerTest {

    @Autowired
    private OrderProducer orderProducer;

    @Value("${spring.embedded.kafka.brokers}")
    private String brokers;

    @Test
    void sendOrder_publishesAvroEventKeyedByOrderId() throws Exception {
        Map<String, Object> props = new HashMap<>();
        props.put("bootstrap.servers", brokers);
        props.put("group.id", "producer-test-group");
        props.put("auto.offset.reset", "earliest");
        props.put("key.deserializer", StringDeserializer.class);
        props.put("value.deserializer", KafkaAvroDeserializer.class);
        props.put("schema.registry.url", "mock://producer-test");
        props.put("specific.avro.reader", true);

        String orderId = UUID.randomUUID().toString();
        OrderPlaced event = TestEvents.order(orderId);

        try (Consumer<String, OrderPlaced> consumer =
                     new DefaultKafkaConsumerFactory<String, OrderPlaced>(props).createConsumer()) {
            consumer.subscribe(List.of(KafkaTopicConfig.ORDER_PLACED_TOPIC));

            orderProducer.sendOrder(event).get(10, TimeUnit.SECONDS);

            ConsumerRecord<String, OrderPlaced> record =
                    KafkaTestUtils.getSingleRecord(consumer, KafkaTopicConfig.ORDER_PLACED_TOPIC);

            assertThat(record.key()).isEqualTo(orderId);
            assertThat(record.value()).isEqualTo(event);
            assertThat(record.value().getSpaceCats()).containsExactly("Murzik", "Luna");
            assertThat(record.value().getTotalAmount()).isEqualTo("21.00");
        }
    }
}