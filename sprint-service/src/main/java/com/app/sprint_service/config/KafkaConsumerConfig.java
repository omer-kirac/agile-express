package com.app.sprint_service.config;

import com.app.sprint_service.event.TaskCreatedEvent;
import com.app.sprint_service.event.TaskDeletedEvent;
import org.apache.kafka.common.serialization.Deserializer;
import org.springframework.beans.factory.annotation.Value;
import com.app.sprint_service.event.SprintCreationFailedEvent;
import com.app.sprint_service.event.ProjectDeletedEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.LongDeserializer;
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

    @Value("${kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${kafka.consumer.group-id}")
    private String consumerGroupId;

    @Value("${kafka.consumer.auto-offset-reset}")
    private String autoOffsetReset;


    private Map<String, Object> createBaseConsumerConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, consumerGroupId);
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, autoOffsetReset);


        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);


        config.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
        config.put(JsonDeserializer.USE_TYPE_INFO_HEADERS, false);

        return config;
    }


    private <K, V> ConsumerFactory<K, V> createConsumerFactory(
            Class<? extends Deserializer<K>> keyDeserializer,
            Class<V> valueType) {

        Map<String, Object> config = createBaseConsumerConfig();
        config.put(ErrorHandlingDeserializer.KEY_DESERIALIZER_CLASS, keyDeserializer);
        config.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class);
        config.put(JsonDeserializer.VALUE_DEFAULT_TYPE, valueType.getCanonicalName());

        return new DefaultKafkaConsumerFactory<>(config);
    }


    private <K, V> ConcurrentKafkaListenerContainerFactory<K, V> createListenerContainerFactory(
            ConsumerFactory<K, V> consumerFactory) {

        ConcurrentKafkaListenerContainerFactory<K, V> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);


        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
        factory.setCommonErrorHandler(new DefaultErrorHandler());

        return factory;
    }

    @Bean
    public ConsumerFactory<Long, TaskCreatedEvent> consumerFactory() {
        return createConsumerFactory(LongDeserializer.class, TaskCreatedEvent.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<Long, TaskCreatedEvent> kafkaListenerContainerFactory() {
        return createListenerContainerFactory(consumerFactory());
    }

    @Bean
    public ConsumerFactory<String, SprintCreationFailedEvent> sprintCreationFailedConsumerFactory() {
        return createConsumerFactory(StringDeserializer.class, SprintCreationFailedEvent.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, SprintCreationFailedEvent> sprintCreationFailedListenerContainerFactory() {
        return createListenerContainerFactory(sprintCreationFailedConsumerFactory());
    }

    @Bean
    public ConsumerFactory<String, ProjectDeletedEvent> projectDeletedConsumerFactory() {
        return createConsumerFactory(StringDeserializer.class, ProjectDeletedEvent.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, ProjectDeletedEvent> projectDeletedListenerContainerFactory() {
        return createListenerContainerFactory(projectDeletedConsumerFactory());
    }

    @Bean
    public ConsumerFactory<Long, TaskDeletedEvent> taskDeletedConsumerFactory() {
        return createConsumerFactory(LongDeserializer.class, TaskDeletedEvent.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<Long, TaskDeletedEvent> taskDeletedListenerContainerFactory() {
        return createListenerContainerFactory(taskDeletedConsumerFactory());
    }
}