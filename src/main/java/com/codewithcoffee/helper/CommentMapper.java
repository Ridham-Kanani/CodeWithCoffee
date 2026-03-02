package com.codewithcoffee.helper;

import com.codewithcoffee.dto.comment.CommentResponse;
import com.codewithcoffee.entities.Comment;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CommentMapper {

    public CommentResponse toDto(Comment comment) {

        List<CommentResponse> replyResponses = null;
        if (comment.getReplies() != null) {
            replyResponses = comment.getReplies().stream()
                    .map(this::toDto) // Recursive call
                    .toList();
        }

        return CommentResponse.builder().id(comment.getId())
                .content(comment.getContent())
                .username(comment.getUser().getUsername())
                .updatedAt(comment.getUpdatedAt())
                .createdAt(comment.getCreatedAt())
                .replies(replyResponses)
                .blogId(comment.getBlog().getId())
                .build();

    }
}
