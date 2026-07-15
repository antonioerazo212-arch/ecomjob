package com.ecomjob.notificationworker.service;

import com.ecomjob.notificationworker.model.NotificationRequest;
import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.locks.ReentrantLock;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class DlqReprocessServiceImpl implements DlqReprocessService {

    private static final int MIN_BATCH_SIZE = 1;

    private final ConsumerFactory<String, NotificationRequest> consumerFactory;
    private final KafkaTemplate<String, NotificationRequest> kafkaTemplate;
    private final String dlqTopic;
    private final String targetTopic;
    private final String consumerGroupId;
    private final int defaultBatchSize;
    private final long defaultPollTimeoutMs;
    private final ReentrantLock reprocessLock = new ReentrantLock();

    public DlqReprocessServiceImpl(
            ConsumerFactory<String, NotificationRequest> consumerFactory,
            KafkaTemplate<String, NotificationRequest> kafkaTemplate,
            @Value("${app.kafka.topics.notification-dlq}") String dlqTopic,
            @Value("${app.kafka.topics.notification}") String targetTopic,
            @Value("${app.kafka.dlq-reprocess.consumer-group-id}") String consumerGroupId,
            @Value("${app.kafka.dlq-reprocess.batch-size}") int defaultBatchSize,
            @Value("${app.kafka.dlq-reprocess.poll-timeout-ms}") long defaultPollTimeoutMs
    ) {
        this.consumerFactory = consumerFactory;
        this.kafkaTemplate = kafkaTemplate;
        this.dlqTopic = dlqTopic;
        this.targetTopic = targetTopic;
        this.consumerGroupId = consumerGroupId;
        this.defaultBatchSize = defaultBatchSize;
        this.defaultPollTimeoutMs = defaultPollTimeoutMs;
    }

    @Override
    public DlqReprocessResult reprocess(int batchSize, Long pollTimeoutMs) {
        if (!reprocessLock.tryLock()) {
            throw new IllegalStateException("DLQ reprocess is already running");
        }

        int resolvedBatchSize = resolveBatchSize(batchSize);
        long resolvedPollTimeoutMs = resolvePollTimeoutMs(pollTimeoutMs);

        Properties consumerProperties = new Properties();
        consumerProperties.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, resolvedBatchSize);
        consumerProperties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);

        try (Consumer<String, NotificationRequest> consumer = consumerFactory.createConsumer(
                consumerGroupId,
                "dlq-reprocessor",
                null,
                consumerProperties
        )) {
            consumer.subscribe(Collections.singletonList(dlqTopic));

            ConsumerRecords<String, NotificationRequest> records =
                    consumer.poll(Duration.ofMillis(resolvedPollTimeoutMs));

            int republished = republish(records);
            if (!records.isEmpty()) {
                consumer.commitSync();
            }

            return new DlqReprocessResult(
                    dlqTopic,
                    targetTopic,
                    resolvedBatchSize,
                    records.count(),
                    republished
            );
        } finally {
            reprocessLock.unlock();
        }
    }

    private int republish(ConsumerRecords<String, NotificationRequest> records) {
        CompletableFuture<?>[] sends = new CompletableFuture<?>[records.count()];
        int index = 0;

        for (ConsumerRecord<String, NotificationRequest> record : records) {
            sends[index] = kafkaTemplate.send(targetTopic, record.key(), record.value());
            index++;
        }

        CompletableFuture.allOf(sends).join();
        return sends.length;
    }

    private int resolveBatchSize(int batchSize) {
        if (batchSize < MIN_BATCH_SIZE) {
            return defaultBatchSize;
        }
        return batchSize;
    }

    private long resolvePollTimeoutMs(Long pollTimeoutMs) {
        if (pollTimeoutMs == null || pollTimeoutMs < 1) {
            return defaultPollTimeoutMs;
        }
        return pollTimeoutMs;
    }
}
