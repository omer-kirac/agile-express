package com.app.project_service.config;

import com.app.project_service.event.ProjectEvent;
import com.app.project_service.event.ProjectDeletedEvent;
import com.app.project_service.event.SprintCreationFailedEvent;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${spring.kafka.consumer.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public KafkaTemplate<String, ProjectEvent> projectEventKafkaTemplate(){
        return new KafkaTemplate<>(projectEventProducerFactory());
    }

    private <T> ProducerFactory<String, T> createProducerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        return new DefaultKafkaProducerFactory<>(config);
    }

    private ProducerFactory<String, ProjectEvent> projectEventProducerFactory() {
        return createProducerFactory();
    }

    @Bean
    public KafkaTemplate<String, ProjectDeletedEvent> projectDeletedEventKafkaTemplate() {
        return new KafkaTemplate<>(projectDeletedEventProducerFactory());
    }

    private ProducerFactory<String, ProjectDeletedEvent> projectDeletedEventProducerFactory() {
        return createProducerFactory();
    }

    @Bean
    public KafkaTemplate<String, SprintCreationFailedEvent> sprintFailedEventKafkaTemplate() {
        return new KafkaTemplate<>(sprintFailedEventProducerFactory());
    }

    private ProducerFactory<String, SprintCreationFailedEvent> sprintFailedEventProducerFactory() {
        return createProducerFactory();
    }
}
