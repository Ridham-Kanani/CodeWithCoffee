package com.codewithcoffee.services;

import com.codewithcoffee.dto.reaction.ReactionRequest;
import com.codewithcoffee.dto.reaction.ReactionResponse;
import org.springframework.stereotype.Service;

@Service
public interface ReactionService {
    public ReactionResponse toggleReaction(ReactionRequest request, String userId);

    public ReactionResponse getReactionStatus(String userId, String blogId);
}
