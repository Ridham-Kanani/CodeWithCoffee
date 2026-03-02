package com.codewithcoffee.dto.reaction;

import com.codewithcoffee.entities.Reaction;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ReactionRequest {
    @NotBlank(message = "Blog id required.")
    private String blogId;

    private Reaction.ReactionType reactionType;
}
