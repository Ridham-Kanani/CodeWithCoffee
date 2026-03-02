package com.codewithcoffee.services;

import com.codewithcoffee.dto.events.LikeEvent;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface LikeEventService {
    public void processEvent(List<LikeEvent> events);
}
