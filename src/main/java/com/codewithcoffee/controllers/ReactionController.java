package com.codewithcoffee.controllers;

import com.codewithcoffee.dto.reaction.ReactionRequest;
import com.codewithcoffee.dto.reaction.ReactionResponse;
import com.codewithcoffee.exceptions.payload.ApiPayload;
import com.codewithcoffee.services.ReactionService;
import com.codewithcoffee.services.UserService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/reactions")
@Tag(name = "Reaction APIs", description = "Reaction on blog post (Like, Dislike)")
public class ReactionController {

    @Autowired
    private ReactionService reactionService;

    @Autowired
    private UserService userService;

    @PostMapping("/reaction")
    public ResponseEntity<?> toggleReaction(@RequestBody ReactionRequest request) {
        ReactionResponse reaction = reactionService.toggleReaction(request, userService.currentUser().getUserId());
        ApiPayload<?> response = ApiPayload.builder()
                .data(reaction)
                .message("Reaction done successfully")
                .status(HttpStatus.CREATED.value())
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    @Hidden
    public ResponseEntity<?> getStatus(@RequestParam String blogId) {
        ReactionResponse reaction = reactionService.getReactionStatus(userService.currentUser().getUserId(), blogId);
        ApiPayload<?> response = ApiPayload.builder()
                .data(reaction)
                .message("Reactions fetched successfully")
                .status(HttpStatus.CREATED.value())
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.ok(response);
    }
}
