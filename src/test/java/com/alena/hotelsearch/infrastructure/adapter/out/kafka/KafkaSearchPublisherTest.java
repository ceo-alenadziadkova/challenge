package com.alena.hotelsearch.infrastructure.adapter.out.kafka;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.application.exception.SearchPublishException;
import com.alena.hotelsearch.infrastructure.adapter.kafka.SearchMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KafkaSearchPublisherTest {

    @Mock
    private KafkaTemplate<Object, Object> kafkaTemplate;

    @Test
    void shouldPublishToConfiguredTopicUsingSearchIdAsKey() {
        KafkaSearchPublisher publisher = new KafkaSearchPublisher(kafkaTemplate, TestData.kafkaProperties());
        when(kafkaTemplate.send(eq(TestData.KAFKA_TOPIC), eq(TestData.SEARCH_ID), any(SearchMessage.class)))
                .thenReturn(CompletableFuture.completedFuture(mock(SendResult.class)));

        publisher.publish(TestData.searchId(), TestData.validSearch());

        ArgumentCaptor<SearchMessage> captor = ArgumentCaptor.forClass(SearchMessage.class);
        verify(kafkaTemplate).send(eq(TestData.KAFKA_TOPIC), eq(TestData.SEARCH_ID), captor.capture());
        SearchMessage message = captor.getValue();
        assertAll(
                () -> assertThat(message.searchId()).isEqualTo(TestData.SEARCH_ID),
                () -> assertThat(message.hotelId()).isEqualTo(TestData.HOTEL_ID),
                () -> assertThat(message.checkIn()).isEqualTo(TestData.CHECK_IN),
                () -> assertThat(message.checkOut()).isEqualTo(TestData.CHECK_OUT),
                () -> assertThat(message.ages()).containsExactlyElementsOf(TestData.AGES)
        );
    }

    @Test
    void shouldFailWhenBrokerRejectsTheMessage() {
        KafkaSearchPublisher publisher = new KafkaSearchPublisher(kafkaTemplate, TestData.kafkaProperties());
        CompletableFuture<SendResult<Object, Object>> failed = new CompletableFuture<>();
        failed.completeExceptionally(new RuntimeException("broker down"));
        when(kafkaTemplate.send(eq(TestData.KAFKA_TOPIC), eq(TestData.SEARCH_ID), any(SearchMessage.class)))
                .thenReturn(failed);

        assertThatThrownBy(() -> publisher.publish(TestData.searchId(), TestData.validSearch()))
                .isInstanceOf(SearchPublishException.class);
    }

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
