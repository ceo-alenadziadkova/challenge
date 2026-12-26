package com.alena.hotelsearch.infrastructure.config;

import com.alena.hotelsearch.domain.exception.InvalidSearchException;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.kafka.autoconfigure.KafkaConfigBuilder;
import org.springframework.boot.kafka.autoconfigure.KafkaConnectionDetails;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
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
public class KafkaConfig implements DisposableBean {

    public static final String SEARCH_KAFKA_TEMPLATE = "searchKafkaTemplate";
    public static final String DLT_KAFKA_TEMPLATE = "dltKafkaTemplate";

    private DefaultKafkaProducerFactory<String, byte[]> dltProducerFactory;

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

    @Bean
    @Primary
    KafkaTemplate<Object, Object> searchKafkaTemplate(ProducerFactory<Object, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean(DLT_KAFKA_TEMPLATE)
    KafkaTemplate<String, byte[]> dltKafkaTemplate(
            KafkaProperties kafkaProperties,
            KafkaConnectionDetails connectionDetails
    ) {
        Map<String, Object> properties = KafkaConfigBuilder.of(kafkaProperties)
                .producer()
                .withConnectionDetails(connectionDetails)
                .build();
        dltProducerFactory = new DefaultKafkaProducerFactory<>(
                properties,
                new StringSerializer(),
                new ByteArraySerializer()
        );
        return new KafkaTemplate<>(dltProducerFactory);
    }

    @Bean
    DeadLetterPublishingRecoverer deadLetterPublishingRecoverer(
            @Qualifier(SEARCH_KAFKA_TEMPLATE) KafkaTemplate<Object, Object> searchKafkaTemplate,
            @Qualifier(DLT_KAFKA_TEMPLATE) KafkaTemplate<String, byte[]> dltKafkaTemplate,
            HotelSearchKafkaProperties properties
    ) {
        Map<Class<?>, KafkaOperations<?, ?>> templates = new LinkedHashMap<>();
        templates.put(byte[].class, dltKafkaTemplate);
        templates.put(Object.class, searchKafkaTemplate);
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

    @Override
    public void destroy() {
        if (dltProducerFactory != null) {
            dltProducerFactory.destroy();
        }
    }
}
