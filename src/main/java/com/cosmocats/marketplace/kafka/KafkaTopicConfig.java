package com.cosmocats.marketplace.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    /** Єдина топіка, яку використовують і продюсер, і консумер. */
    public static final String ORDER_PLACED_TOPIC = "order-placed";

    @Bean
    public NewTopic orderPlacedTopic() {
        return TopicBuilder.name(ORDER_PLACED_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
