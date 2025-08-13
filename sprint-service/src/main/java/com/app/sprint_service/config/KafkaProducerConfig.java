package com.app.sprint_service.config;

import com.app.sprint_service.event.SprintCreatedEvent;
import org.springframework.beans.factory.annotation.Value;
import com.app.sprint_service.event.SprintDeletedEvent;
import com.app.sprint_service.event.TaskCreationFailedEvent;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.LongSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfig {

    @Value("${kafka.bootstrap-servers}")
    private String bootstrapServers;


    private Map<String, Object> createBaseProducerConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, LongSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        return config;
    }


    private <K, V> ProducerFactory<K, V> createProducerFactory() {
        return new DefaultKafkaProducerFactory<>(createBaseProducerConfig());
    }

    @Bean
    public ProducerFactory<Long, SprintCreatedEvent> sprintEventProducerFactory() {
        return createProducerFactory();
    }

    @Bean
    public KafkaTemplate<Long, SprintCreatedEvent> sprintEventKafkaTemplate() {
        return new KafkaTemplate<>(sprintEventProducerFactory());
    }

    @Bean
    public ProducerFactory<Long, TaskCreationFailedEvent> taskEventProducerFactory() {
        return createProducerFactory();
    }

    @Bean
    public KafkaTemplate<Long, TaskCreationFailedEvent> taskEventKafkaTemplate() {
        return new KafkaTemplate<>(taskEventProducerFactory());
    }

    @Bean
    public ProducerFactory<Long, SprintDeletedEvent> sprintDeletedEventProducerFactory() {
        return createProducerFactory();
    }

    @Bean
    public KafkaTemplate<Long, SprintDeletedEvent> sprintDeletedEventKafkaTemplate() {
        return new KafkaTemplate<>(sprintDeletedEventProducerFactory());
    }
}
