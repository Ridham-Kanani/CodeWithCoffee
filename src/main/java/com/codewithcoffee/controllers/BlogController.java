package com.codewithcoffee.controllers;

import com.codewithcoffee.dto.blog.BlogResponse;
import com.codewithcoffee.dto.blog.CreateBlogRequest;
import com.codewithcoffee.dto.blog.UpdateBlogRequest;
import com.codewithcoffee.entities.BlogDocument;
import com.codewithcoffee.entities.User;
import com.codewithcoffee.exceptions.payload.ApiPayload;
import com.codewithcoffee.repositories.BlogSearchRepository;
import com.codewithcoffee.services.BlogService;
import com.codewithcoffee.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/blogs")
@Tag(name = "Blog Post APIs", description = "Blog post related (create, edit, update, search etc.) APIs")
public class BlogController {

    @Autowired
    private BlogService blogService;

    @Autowired
    private UserService userService;

    @Autowired
    private BlogSearchRepository blogSearchRepository;

    @PostMapping("/create")
    public ResponseEntity<?> createBlog(@RequestPart(value = "coverImage", required = false) MultipartFile coverImage,
                                        @RequestPart("request") @Valid CreateBlogRequest request) {

        BlogResponse blog = blogService.createBlog(request, coverImage);

        ApiPayload<?> response = ApiPayload.builder()
                .data(blog)
                .message("Blog created successfully")
                .status(HttpStatus.CREATED.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/update")
    @PreAuthorize("@blogSecurity.isBlogOwnerOrAdmin(#id)")
    public ResponseEntity<?> updateBlog(@RequestParam("blog_id") String id,
                                        @RequestPart(value = "coverImage", required = false) MultipartFile coverImage,
                                        @RequestPart("request") @Valid UpdateBlogRequest request) {

        BlogResponse blog = blogService.updateBlog(id, request, coverImage);

        ApiPayload<?> response = ApiPayload.builder()
                .data(blog)
                .message("Blog updated successfully")
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/get")
    public ResponseEntity<?> getBlogById(@RequestParam("blog_id") String id) {

        BlogResponse blog = blogService.getBlogById(id);

        ApiPayload<?> response = ApiPayload.builder()
                .data(blog)
                .message("Blog fetched successfully")
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/get/all")
    public ResponseEntity<?> getAllBlogs(@RequestParam int page, @RequestParam int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<BlogResponse> blogs = blogService.getAllBlogs(pageable);

        ApiPayload<?> response = ApiPayload.builder()
                .data(blogs)
                .message("Blog fetched successfully")
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete")
    @PreAuthorize("@blogSecurity.isBlogOwnerOrAdmin(#id)")
    public ResponseEntity<?> deleteBlog(@RequestParam("blog_id") String id) {
        User user = userService.currentUser();
        blogService.deleteBlog(id, user.getUserId());

        ApiPayload<Void> response = ApiPayload.<Void>builder()
                .data(null)
                .message("Blog deleted successfully")
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<BlogDocument>> searchBlogs(
            @RequestParam String query,
            @RequestParam int page,
            @RequestParam int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BlogDocument> blogs = blogSearchRepository.findByMultiFieldSearch(query, pageable);
        return ResponseEntity.ok(blogs);
    }
}
