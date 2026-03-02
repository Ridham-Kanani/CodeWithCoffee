package com.codewithcoffee.kafka;

import com.codewithcoffee.dto.events.LikeEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LikeEventProducer {

    private final KafkaTemplate<String, LikeEvent> kafkaTemplate;

    public void sendLikeEvent(LikeEvent event) {
        String key = event.getUserId() + ":" + event.getBlogId();
        kafkaTemplate.send("like-events", key, event);
    }
}