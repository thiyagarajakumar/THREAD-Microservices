
package com.thread.searchservice.kafka;

import com.thread.searchservice.dto.PostEvent;
import com.thread.searchservice.service.SearchService;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PostEventConsumer {

    private final SearchService searchService;

    public PostEventConsumer(SearchService searchService) {
        this.searchService = searchService;
    }

   @KafkaListener(topics = "post-events-clean", groupId = "search-service-group")
    public void consumePostEvent(PostEvent event) {

        System.out.println("Received Kafka Event: " + event.getEventType());

        switch (event.getEventType()) {

            case "POST_CREATED":
                searchService.createPost(event);
                break;

            case "POST_UPDATED":
                searchService.updatePost(event);
                break;

            case "POST_DELETED":
                searchService.deletePost(event.getPostId());
                break;

            default:
                System.out.println("Unknown event type: " + event.getEventType());
        }
    }
}
