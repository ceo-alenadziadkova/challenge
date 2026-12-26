package com.alena.hotelsearch.infrastructure.config;

import com.alena.hotelsearch.domain.exception.InvalidSearchException;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
@EnableConfigurationProperties(HotelSearchKafkaProperties.class)
public class KafkaConfig {

    private static final String DLT_KAFKA_TEMPLATE = "dltKafkaTemplate";

    @Bean
    NewTopic searchTopic(HotelSearchKafkaProperties properties) {
        return TopicBuilder.name(properties.topic())
                .partitions(properties.partitions())
                .replicas(properties.replicas())
                .build();
    }

    @Bean
    NewTopic searchDeadLetterTopic(HotelSearchKafkaProperties properties) {
        return TopicBuilder.name(properties.dlt())
                .partitions(properties.partitions())
                .replicas(properties.replicas())
                .build();
    }

    @Bean(name = DLT_KAFKA_TEMPLATE, defaultCandidate = false)
    KafkaTemplate<Object, Object> dltKafkaTemplate(ProducerFactory<Object, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory, Map.of(
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, ByteArraySerializer.class
        ));
    }

    @Bean
    DeadLetterPublishingRecoverer deadLetterPublishingRecoverer(
            KafkaTemplate<Object, Object> kafkaTemplate,
            @Qualifier(DLT_KAFKA_TEMPLATE) KafkaTemplate<Object, Object> dltKafkaTemplate,
            HotelSearchKafkaProperties properties
    ) {
        Map<Class<?>, KafkaOperations<?, ?>> templates = new LinkedHashMap<>();
        templates.put(byte[].class, dltKafkaTemplate);
        templates.put(Object.class, kafkaTemplate);
        return new DeadLetterPublishingRecoverer(
                templates,
                (record, exception) -> new TopicPartition(properties.dlt(), record.partition())
        );
    }

    @Bean
    DefaultErrorHandler kafkaErrorHandler(
            DeadLetterPublishingRecoverer recoverer,
            HotelSearchKafkaProperties properties
    ) {
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(
                recoverer,
                new FixedBackOff(properties.retryInterval().toMillis(), properties.retryAttempts())
        );
        errorHandler.addNotRetryableExceptions(InvalidSearchException.class);
        return errorHandler;
    }
}
