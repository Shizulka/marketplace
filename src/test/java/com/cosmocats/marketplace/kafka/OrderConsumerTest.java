package com.cosmocats.marketplace.kafka;

import com.cosmocats.marketplace.infrastructure.persistence.entity.PlacedOrderEntity;
import com.cosmocats.marketplace.infrastructure.persistence.repository.PlacedOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.test.context.EmbeddedKafka;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Повний шлях Producer -> EmbeddedKafka -> @KafkaListener -> репозиторій (репозиторій — мок).
 */
@SpringBootTest(
        classes = {KafkaAutoConfiguration.class, KafkaTopicConfig.class,
                OrderProducer.class, OrderConsumer.class, OrderConsumerTest.Config.class},
        properties = {
                "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
                "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
                "spring.kafka.producer.value-serializer=io.confluent.kafka.serializers.KafkaAvroSerializer",
                "spring.kafka.consumer.group-id=order-consumer-test",
                "spring.kafka.consumer.auto-offset-reset=earliest",
                "spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer",
                "spring.kafka.consumer.value-deserializer=io.confluent.kafka.serializers.KafkaAvroDeserializer",
                "spring.kafka.properties.specific.avro.reader=true",
                "spring.kafka.properties.schema.registry.url=mock://consumer-test",
                "spring.kafka.listener.auto-startup=true",
        })
@EmbeddedKafka(partitions = 1, topics = KafkaTopicConfig.ORDER_PLACED_TOPIC)
class OrderConsumerTest {

    @TestConfiguration
    static class Config {
        @Bean
        PlacedOrderRepository placedOrderRepository() {
            return mock(PlacedOrderRepository.class);
        }
    }

    @Autowired
    private OrderProducer orderProducer;

    @Autowired
    private PlacedOrderRepository repository;

    @BeforeEach
    void resetMock() {
        reset(repository);
    }

    @Test
    void consumeOrder_savesOrderToDatabase() throws Exception {
        String orderId = UUID.randomUUID().toString();
        orderProducer.sendOrder(TestEvents.order(orderId)).get(10, TimeUnit.SECONDS);

        ArgumentCaptor<PlacedOrderEntity> captor = ArgumentCaptor.forClass(PlacedOrderEntity.class);
        verify(repository, timeout(15_000)).save(captor.capture());

        PlacedOrderEntity saved = captor.getValue();
        assertThat(saved.getOrderId()).isEqualTo(orderId);
        assertThat(saved.getTotalAmount()).isEqualByComparingTo(new BigDecimal("21.00"));
        assertThat(saved.getSpaceCats()).isEqualTo("Murzik, Luna");
        assertThat(saved.getItems()).hasSize(1);
        assertThat(saved.getItems().get(0).getProductName()).isEqualTo("Laser pointer");
        assertThat(saved.getItems().get(0).getQuantity()).isEqualTo(2);
    }

    @Test
    void consumeOrder_ignoresDuplicateDelivery() throws Exception {
        String duplicateId = UUID.randomUUID().toString();
        String freshId = UUID.randomUUID().toString();
        when(repository.existsById(duplicateId)).thenReturn(true);

        orderProducer.sendOrder(TestEvents.order(duplicateId)).get(10, TimeUnit.SECONDS);
        orderProducer.sendOrder(TestEvents.order(freshId)).get(10, TimeUnit.SECONDS);

        // Коли збережено другу подію, перша (дублікат) гарантовано вже оброблена
        ArgumentCaptor<PlacedOrderEntity> captor = ArgumentCaptor.forClass(PlacedOrderEntity.class);
        verify(repository, timeout(15_000)).save(captor.capture());
        assertThat(captor.getValue().getOrderId()).isEqualTo(freshId);
        verify(repository, never()).save(org.mockito.ArgumentMatchers.argThat(
                e -> e != null && duplicateId.equals(e.getOrderId())));
    }
}
