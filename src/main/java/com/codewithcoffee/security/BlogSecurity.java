package com.codewithcoffee.security;

import com.codewithcoffee.dto.blog.BlogResponse;
import com.codewithcoffee.entities.User;
import com.codewithcoffee.services.BlogService;
import com.codewithcoffee.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.SQLOutput;

@Component
public class BlogSecurity {

    @Autowired
    private BlogService blogService;

    @Autowired
    private UserService userService;

    public boolean isBlogOwnerOrAdmin(String id) {
        User user = userService.currentUser();
        BlogResponse blog = blogService.getBlogById(id);
        return user.getRole().toString().equals("ROLE_ADMIN") || user.getUsername().equals(blog.getAuthorName());
    }
}
