package com.codewithcoffee.kafka;

import com.codewithcoffee.entities.Reaction;
import com.codewithcoffee.dto.events.LikeEvent;
import com.codewithcoffee.repositories.ReactionRepository;
import com.codewithcoffee.services.LikeEventService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LikeEventConsumer {

    @Autowired
    private LikeEventService likeEventService;

    @KafkaListener(topics = "like-events", containerFactory = "likeListenerFactory")
    public void consume(List<LikeEvent> events, Acknowledgment ack) {
        likeEventService.processEvent(events);
        ack.acknowledge();
    }
}
