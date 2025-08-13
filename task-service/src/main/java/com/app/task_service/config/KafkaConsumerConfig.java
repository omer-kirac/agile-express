package com.app.task_service.config;

import com.app.task_service.event.SprintDeletedEvent;
import com.app.task_service.event.TaskCreationFailedEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

@EnableKafka
@Configuration
public class KafkaConsumerConfig {

    private static final String BOOTSTRAP_SERVERS = "localhost:9092";
    private static final String GROUP_ID = "task-service-group";


    private <T> Map<String, Object> createConsumerConfig(Class<T> valueType) {
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP_SERVERS);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, GROUP_ID);
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        // ErrorHandlingDeserializer configuration
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);

        // Delegate deserializers
        config.put(ErrorHandlingDeserializer.KEY_DESERIALIZER_CLASS, StringDeserializer.class);
        config.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class);

        // JsonDeserializer specific config
        config.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
        config.put(JsonDeserializer.VALUE_DEFAULT_TYPE, valueType.getCanonicalName());
        config.put(JsonDeserializer.USE_TYPE_INFO_HEADERS, false);

        return config;
    }


    private <T> ConsumerFactory<String, T> createConsumerFactory(Class<T> valueType) {
        return new DefaultKafkaConsumerFactory<>(createConsumerConfig(valueType));
    }


    private <T> ConcurrentKafkaListenerContainerFactory<String, T> createKafkaListenerContainerFactory(
            ConsumerFactory<String, T> consumerFactory, boolean enableManualAck) {
        ConcurrentKafkaListenerContainerFactory<String, T> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setCommonErrorHandler(new DefaultErrorHandler());

        if (enableManualAck) {
            factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
        }

        return factory;
    }

    @Bean
    public ConsumerFactory<String, TaskCreationFailedEvent> consumerFactory() {
        return createConsumerFactory(TaskCreationFailedEvent.class);
    }

    @Bean
    public ConsumerFactory<String, SprintDeletedEvent> sprintDeletedConsumerFactory() {
        return createConsumerFactory(SprintDeletedEvent.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, TaskCreationFailedEvent> kafkaListenerContainerFactory() {
        return createKafkaListenerContainerFactory(consumerFactory(), true);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, SprintDeletedEvent> sprintDeletedKafkaListenerContainerFactory() {
        return createKafkaListenerContainerFactory(sprintDeletedConsumerFactory(), false);
    }
}