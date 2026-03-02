package com.codewithcoffee.services;

import com.codewithcoffee.dto.comment.CreateCommentRequest;
import com.codewithcoffee.dto.comment.UpdateCommentRequest;
import com.codewithcoffee.entities.Comment;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CommentService {
    public Comment createComment(CreateCommentRequest request, String blogId, String parentCommentId);

    public Comment updateComment(UpdateCommentRequest request, String id);

    public void deleteComment(String id);

    public Comment getCommentById(String id);

    public List<Comment> getCommentsByBlog(String blogId);
}
