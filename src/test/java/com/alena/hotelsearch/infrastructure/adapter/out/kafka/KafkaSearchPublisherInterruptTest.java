package com.alena.hotelsearch.infrastructure.adapter.out.kafka;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.application.exception.SearchPublishException;
import com.alena.hotelsearch.infrastructure.adapter.kafka.SearchMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KafkaSearchPublisherInterruptTest {

    @Mock
    private KafkaTemplate<Object, Object> kafkaTemplate;

    @Test
    void shouldRestoreInterruptFlagWhenSendIsInterrupted() {
        KafkaSearchPublisher publisher = new KafkaSearchPublisher(kafkaTemplate, TestData.kafkaProperties());
        CompletableFuture<SendResult<Object, Object>> pending = new CompletableFuture<>() {
            @Override
            public SendResult<Object, Object> get(long timeout, TimeUnit unit) throws InterruptedException {
                throw new InterruptedException("stopped");
            }
        };
        when(kafkaTemplate.send(eq(TestData.KAFKA_TOPIC), eq(TestData.SEARCH_ID), any(SearchMessage.class)))
                .thenReturn(pending);

        assertThatThrownBy(() -> publisher.publish(TestData.searchId(), TestData.validSearch()))
                .isInstanceOf(SearchPublishException.class);
        assertThat(Thread.currentThread().isInterrupted()).isTrue();
        Thread.interrupted();
    }
}
