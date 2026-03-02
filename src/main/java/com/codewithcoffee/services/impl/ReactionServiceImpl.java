package com.codewithcoffee.services.impl;

import com.codewithcoffee.dto.blog.BlogResponse;
import com.codewithcoffee.dto.events.LikeEvent;
import com.codewithcoffee.dto.reaction.ReactionRequest;
import com.codewithcoffee.dto.reaction.ReactionResponse;
import com.codewithcoffee.entities.Blog;
import com.codewithcoffee.entities.Reaction;
import com.codewithcoffee.kafka.LikeEventProducer;
import com.codewithcoffee.repositories.BlogRepository;
import com.codewithcoffee.repositories.ReactionRepository;
import com.codewithcoffee.services.BlogService;
import com.codewithcoffee.services.ReactionService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ReactionServiceImpl implements ReactionService {

    @Autowired
    private BlogService blogService;

    @Autowired
    private ReactionRepository reactionRepository;

    @Autowired
    private BlogRepository blogRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private LikeEventProducer likeProducer;

    private final String LIKE_COUNT_KEY_PREFIX = "blog:like:count:";
    private final String USER_LIKED_FLAG_PREFIX = "blog:liked-by:";

    @Override
    @Transactional
    public ReactionResponse toggleReaction(ReactionRequest request, String userId) {

        BlogResponse blog = blogService.getBlogById(request.getBlogId());
        String blogId = request.getBlogId();
        Reaction.ReactionType newType = request.getReactionType();

        if (redisTemplate.hasKey(USER_LIKED_FLAG_PREFIX + userId + ":" + blogId)) {
            Boolean isLikedByUser = (Boolean) redisTemplate.opsForValue().get(USER_LIKED_FLAG_PREFIX + userId + ":" + blogId);

            if (Boolean.TRUE.equals(isLikedByUser)) {
                redisTemplate.opsForValue().decrement(LIKE_COUNT_KEY_PREFIX + blogId);

                LikeEvent event = new LikeEvent(userId, blogId, LikeEvent.LikeEventType.DELETE_LIKE, System.currentTimeMillis());
                likeProducer.sendLikeEvent(event);
            } else {
                redisTemplate.opsForValue().increment(LIKE_COUNT_KEY_PREFIX + blogId);

                LikeEvent event = new LikeEvent(userId, blogId, LikeEvent.LikeEventType.SAVE_LIKE, System.currentTimeMillis());
                likeProducer.sendLikeEvent(event);
            }

            redisTemplate.opsForValue().set(USER_LIKED_FLAG_PREFIX + userId + ":" + blogId, Boolean.FALSE.equals(isLikedByUser), Duration.ofSeconds(60));
        } else {
            Optional<Reaction> existing = reactionRepository.findByUserIdAndBlogId(userId, blogId);

            if (existing.isPresent()) {

                redisTemplate.opsForValue().decrement(LIKE_COUNT_KEY_PREFIX + blogId);

                LikeEvent event = new LikeEvent(userId, blogId, LikeEvent.LikeEventType.DELETE_LIKE, System.currentTimeMillis());
                likeProducer.sendLikeEvent(event);

                redisTemplate.opsForValue().set(USER_LIKED_FLAG_PREFIX + userId + ":" + blogId, false, Duration.ofSeconds(60));
            } else {

                redisTemplate.opsForValue().increment(LIKE_COUNT_KEY_PREFIX + blogId);

                LikeEvent event = new LikeEvent(userId, blogId, LikeEvent.LikeEventType.SAVE_LIKE, System.currentTimeMillis());
                likeProducer.sendLikeEvent(event);

                redisTemplate.opsForValue().set(USER_LIKED_FLAG_PREFIX + userId + ":" + blogId, true, Duration.ofSeconds(60));
            }
        }

        return getReactionStatus(userId, blogId);
    }

    @Override
    public ReactionResponse getReactionStatus(String userId, String blogId) {
        Optional<Reaction> existing = reactionRepository.findByUserIdAndBlogId(userId, blogId);

        Integer count = (Integer) redisTemplate.opsForValue().get(LIKE_COUNT_KEY_PREFIX + blogId);
        long likeCount = (long) count;

        ReactionResponse response = new ReactionResponse();
        response.setLikeCount(likeCount);
        response.setLiked(existing.isPresent() && existing.get().getReactionType() == Reaction.ReactionType.LIKE);

        return response;
    }

    @Scheduled(fixedRate = 3600000)
    public void updateLikeCount() {
        List<Blog> blogs = blogRepository.findAll();
        List<Blog> latestLikeCount = new ArrayList<>();

        for (Blog blog : blogs) {
            long likeCount = 0;
            if (redisTemplate.hasKey(LIKE_COUNT_KEY_PREFIX + blog.getId())) {
                Integer count = (Integer) redisTemplate.opsForValue().get(LIKE_COUNT_KEY_PREFIX + blog.getId());
                likeCount = (long) count;
            }
            blog.setLikeCount(likeCount);
            latestLikeCount.add(blog);
        }

        blogRepository.saveAll(latestLikeCount);
    }
}
