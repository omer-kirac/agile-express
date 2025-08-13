package com.app.task_service.config;

import com.app.task_service.event.TaskCreatedEvent;
import com.app.task_service.event.TaskDeletedEvent;
import com.app.task_service.event.TaskEvent;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.LongSerializer;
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

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;


    private <K, V> ProducerFactory<K, V> createProducerFactory(Class<?> keySerializer, Class<?> valueSerializer) {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, keySerializer);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, valueSerializer);
        config.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        return new DefaultKafkaProducerFactory<>(config);
    }


    @Bean
    public ProducerFactory<Long, TaskCreatedEvent> taskCreatedEventProducerFactory() {
        return createProducerFactory(LongSerializer.class, JsonSerializer.class);
    }

    @Bean
    public ProducerFactory<Long, TaskDeletedEvent> taskDeletedEventProducerFactory() {
        return createProducerFactory(LongSerializer.class, JsonSerializer.class);
    }


    @Bean
    public ProducerFactory<String, TaskEvent> taskEventProducerFactory() {
        return createProducerFactory(StringSerializer.class, JsonSerializer.class);
    }


    @Bean
    public KafkaTemplate<Long, TaskCreatedEvent> taskCreatedEventKafkaTemplate() {
        return new KafkaTemplate<>(taskCreatedEventProducerFactory());
    }

    @Bean
    public KafkaTemplate<String, TaskEvent> taskEventKafkaTemplate() {
        return new KafkaTemplate<>(taskEventProducerFactory());
    }

    @Bean
    public KafkaTemplate<Long, TaskDeletedEvent> taskDeletedEventKafkaTemplate() {
        return new KafkaTemplate<>(taskDeletedEventProducerFactory());
    }
}
