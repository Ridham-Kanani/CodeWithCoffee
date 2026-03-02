package com.codewithcoffee.repositories;

import com.codewithcoffee.entities.Reaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReactionRepository extends JpaRepository<Reaction, String> {
    Optional<Reaction> findByUserIdAndBlogId(String userId, String blogId);

    void deleteByUserIdAndBlogId(String userId, String blogId);

    long countByBlogIdAndReactionType(String blogId, Reaction.ReactionType reactionType);
}
