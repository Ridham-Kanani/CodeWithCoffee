package com.codewithcoffee.services.impl;

import com.codewithcoffee.dto.events.LikeEvent;
import com.codewithcoffee.entities.Reaction;
import com.codewithcoffee.repositories.ReactionRepository;
import com.codewithcoffee.services.LikeEventService;
import jakarta.transaction.Transactional;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LikeEventServiceImpl implements LikeEventService {

    @Autowired
    private ReactionRepository reactionRepository;

    @Transactional
    @Override
    public void processEvent(List<LikeEvent> events) {
        List<Reaction> likesToSave = new ArrayList<>();
        List<Pair<String, String>> likesToDelete = new ArrayList<>();

        for (LikeEvent event : events) {
            if (event.getEventType() == LikeEvent.LikeEventType.SAVE_LIKE) {
                Reaction reaction = new Reaction();
                reaction.setUserId(event.getUserId());
                reaction.setBlogId(event.getBlogId());
                reaction.setReactionType(Reaction.ReactionType.LIKE);
                likesToSave.add(reaction);
            } else {
                likesToDelete.add(Pair.of(event.getUserId(), event.getBlogId()));
            }
        }

        if (!likesToSave.isEmpty()) {
            reactionRepository.saveAll(likesToSave); // Batch insert
        }

        if (!likesToDelete.isEmpty()) {
            for (Pair<String, String> pair : likesToDelete) {
                reactionRepository.deleteByUserIdAndBlogId(pair.getLeft(), pair.getRight());
            }
        }
    }
}
