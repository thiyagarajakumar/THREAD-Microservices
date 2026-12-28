
package com.thread.notificationservice.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PostEventConsumer {

    @KafkaListener(
        topics = "post-events-clean",
        groupId = "notification-service-group"
    )
    public void consumePostEvent(String message) {

        System.out.println("Received Kafka Event:");
        System.out.println(message);
    }
}
