package com.codewithcoffee.services.impl;

import com.codewithcoffee.dto.comment.CreateCommentRequest;
import com.codewithcoffee.dto.comment.UpdateCommentRequest;
import com.codewithcoffee.entities.Blog;
import com.codewithcoffee.entities.Comment;
import com.codewithcoffee.entities.User;
import com.codewithcoffee.exceptions.ResourceNotFoundException;
import com.codewithcoffee.repositories.BlogRepository;
import com.codewithcoffee.repositories.CommentRepository;
import com.codewithcoffee.services.CommentService;
import com.codewithcoffee.services.UserService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class CommentServiceImpl implements CommentService {

    @Autowired
    private BlogRepository blogRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserService userService;

    @Override
    public Comment createComment(CreateCommentRequest request, String blogId, String parentCommentId) {

        String content = request.getContent();
        Blog blog = blogRepository.findById(blogId).orElseThrow(() -> new ResourceNotFoundException("Blog with ID : " + blogId + " not found"));
        User user = userService.currentUser();

        Comment parentComment = null;
        if (parentCommentId != null) {
            parentComment = getCommentById(parentCommentId);
        }

        Comment comment = Comment.builder()
                .blog(blog)
                .user(user)
                .content(content)
                .parentComment(parentComment)
                .build();
        return commentRepository.save(comment);
    }

    @Override
    public Comment updateComment(UpdateCommentRequest request, String id) {
        String content = request.getContent();
        Comment comment = getCommentById(id);
        comment.setContent(content);
        return commentRepository.save(comment);
    }

    @Override
    @Transactional
    public void deleteComment(String id) {
        commentRepository.deleteById(id);
    }

    @Override
    public Comment getCommentById(String id) {
        return commentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Comment with Id : " + id + " not found"));
    }


    @Override
    public List<Comment> getCommentsByBlog(String blogId) {
        Blog blog = blogRepository.findById(blogId).orElseThrow(() -> new ResourceNotFoundException("Blog with ID : " + blogId + " not found"));
        return commentRepository.findByBlog(blog);
    }
}
