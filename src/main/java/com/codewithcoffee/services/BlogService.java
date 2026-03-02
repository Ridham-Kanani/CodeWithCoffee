package com.codewithcoffee.services;

import com.codewithcoffee.dto.blog.BlogResponse;
import com.codewithcoffee.dto.blog.CreateBlogRequest;
import com.codewithcoffee.dto.blog.UpdateBlogRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public interface BlogService {
    public BlogResponse createBlog(CreateBlogRequest request, MultipartFile coverImage);

    public BlogResponse updateBlog(String id, UpdateBlogRequest request, MultipartFile coverImage);

    public void deleteBlog(String id, String userId);

    public BlogResponse getBlogById(String id);

    public Page<BlogResponse> getAllBlogs(Pageable pageable);
}
