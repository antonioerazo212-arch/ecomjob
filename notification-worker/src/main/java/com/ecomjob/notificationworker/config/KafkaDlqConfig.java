package com.ecomjob.notificationworker.config;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.util.backoff.FixedBackOff;

import com.ecomjob.notificationworker.model.NotificationRequest;

@Configuration
public class KafkaDlqConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaDlqConfig.class);

    @Bean
    public KafkaAdmin kafkaAdmin(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers
    ) {
        Map<String, Object> configs = new HashMap<>();
        configs.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        return new KafkaAdmin(configs);
    }

    @Bean
    public NewTopic notificationDlqTopic(
            @Value("${app.kafka.topics.notification-dlq}") String topicName
    ) {
        return TopicBuilder.name(topicName)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, NotificationRequest> kafkaListenerContainerFactory(
            ConsumerFactory<String, NotificationRequest> consumerFactory,
            DefaultErrorHandler notificationDlqErrorHandler
    ) {
        ConcurrentKafkaListenerContainerFactory<String, NotificationRequest> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setCommonErrorHandler(notificationDlqErrorHandler);
        return factory;
    }

    @Bean
    public DefaultErrorHandler notificationDlqErrorHandler(
            KafkaTemplate<String, NotificationRequest> kafkaTemplate,
            @Value("${app.kafka.topics.notification-dlq}") String dlqTopic,
            @Value("${app.kafka.retry.max-attempts}") long maxAttempts,
            @Value("${app.kafka.retry.backoff-ms}") long backoffMs
    ) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (record, exception) -> {
                    LOGGER.error(
                            "Sending notification record to DLQ. topic={}, partition={}, offset={}, dlqTopic={}",
                            record.topic(),
                            record.partition(),
                            record.offset(),
                            dlqTopic,
                            exception
                    );
                    return new TopicPartition(dlqTopic, record.partition());
                }
        );

        return new DefaultErrorHandler(recoverer, new FixedBackOff(backoffMs, maxAttempts));
    }
}
