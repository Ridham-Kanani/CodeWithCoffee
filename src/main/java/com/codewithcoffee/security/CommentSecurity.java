package com.codewithcoffee.security;

import com.codewithcoffee.entities.Comment;
import com.codewithcoffee.entities.User;
import com.codewithcoffee.services.CommentService;
import com.codewithcoffee.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CommentSecurity {

    @Autowired
    private CommentService commentService;

    @Autowired
    private UserService userService;

    public boolean isCommentOwnerOrAdmin(String id) {
        Comment comment = commentService.getCommentById(id);
        User user = userService.currentUser();
        return user.getRole().toString().equals("ROLE_ADMIN") || comment.getUser().getUserId().equals(user.getUserId());
    }
}
