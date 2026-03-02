package com.codewithcoffee.controllers;

import com.codewithcoffee.dto.comment.CommentResponse;
import com.codewithcoffee.dto.comment.CreateCommentRequest;
import com.codewithcoffee.dto.comment.UpdateCommentRequest;
import com.codewithcoffee.entities.Comment;
import com.codewithcoffee.exceptions.payload.ApiPayload;
import com.codewithcoffee.helper.CommentMapper;
import com.codewithcoffee.repositories.CommentRepository;
import com.codewithcoffee.services.CommentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/comments")
@Tag(name = "Comment APIs",description = "Create, Edit or Delete comments on blog post")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private CommentMapper commentMapper;

    @PostMapping("/create")
    public ResponseEntity<?> createComment(@RequestBody @Valid CreateCommentRequest request,
                                           @RequestParam("blog_id") String blogId,
                                           @RequestParam(value = "parent_comment_id", required = false) String parentCommentId) {

        Comment comment = commentService.createComment(request, blogId, parentCommentId);
        CommentResponse commentResponse = commentMapper.toDto(comment);
        ApiPayload<?> response = ApiPayload.builder()
                .data(commentResponse)
                .message("Comment done successfully")
                .status(HttpStatus.CREATED.value())
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/get")
    public ResponseEntity<?> getCommentById(@RequestParam("comment_id") String id) {
        Comment comment = commentService.getCommentById(id);
        CommentResponse commentResponse = commentMapper.toDto(comment);
        ApiPayload<?> response = ApiPayload.builder()
                .data(commentResponse)
                .message("Comment fetched successfully")
                .status(HttpStatus.CREATED.value())
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/update")
    @PreAuthorize("@commentSecurity.isCommentOwnerOrAdmin(#id)")
    public ResponseEntity<?> updateComment(@RequestBody UpdateCommentRequest request, @RequestParam("comment_id") String id) {

        Comment comment = commentService.updateComment(request, id);
        CommentResponse commentResponse = commentMapper.toDto(comment);

        ApiPayload<?> response = ApiPayload.builder()
                .data(commentResponse)
                .message("Comment updated successfully")
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete")
    @PreAuthorize("@commentSecurity.isCommentOwnerOrAdmin(#id)")
    public ResponseEntity<?> deleteComment(@RequestParam("comment_id") String id) {
        commentService.deleteComment(id);

        ApiPayload<?> response = ApiPayload.builder()
                .data(null)
                .message("Comment deleted successfully")
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/get/by-blog")
    public ResponseEntity<?> getCommentsByBlog(@RequestParam("blog_id") String blogId) {
        List<Comment> comments = commentService.getCommentsByBlog(blogId);

        // Converting Comment in to CommentResponse
        List<CommentResponse> commentsList = comments.stream().map(comment -> {
            return commentMapper.toDto(comment);
        }).toList();

        ApiPayload<?> response = ApiPayload.builder()
                .data(commentsList)
                .message("Comment fetched successfully")
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }
}
