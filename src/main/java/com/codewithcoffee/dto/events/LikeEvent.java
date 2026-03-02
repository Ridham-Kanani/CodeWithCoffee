package com.codewithcoffee.dto.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LikeEvent {
    private String userId;
    private String blogId;
    private LikeEventType eventType;
    private long timestamp;

    public enum LikeEventType {
        SAVE_LIKE,
        DELETE_LIKE
    }
}
