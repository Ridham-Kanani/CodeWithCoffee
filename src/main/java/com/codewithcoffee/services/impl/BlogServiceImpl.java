package com.codewithcoffee.services.impl;

import com.codewithcoffee.dto.blog.BlogResponse;
import com.codewithcoffee.dto.blog.CreateBlogRequest;
import com.codewithcoffee.dto.blog.UpdateBlogRequest;
import com.codewithcoffee.entities.Blog;
import com.codewithcoffee.entities.BlogDocument;
import com.codewithcoffee.entities.Comment;
import com.codewithcoffee.entities.Tag;
import com.codewithcoffee.exceptions.ResourceConflictException;
import com.codewithcoffee.exceptions.ResourceNotFoundException;
import com.codewithcoffee.helper.BlogMapper;
import com.codewithcoffee.repositories.BlogRepository;
import com.codewithcoffee.repositories.BlogSearchRepository;
import com.codewithcoffee.repositories.CommentRepository;
import com.codewithcoffee.repositories.TagRepository;
import com.codewithcoffee.services.BlogService;
import com.codewithcoffee.services.FileStorageService;
import com.codewithcoffee.services.UserService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BlogServiceImpl implements BlogService {

    @Autowired
    private BlogRepository blogRepository;

    @Autowired
    private BlogSearchRepository blogSearchRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private BlogMapper blogMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private TagRepository tagRepository;

    @Override
    public BlogResponse createBlog(CreateBlogRequest request, MultipartFile coverImage) {

        String url = null;
        String fileName = null;

        // Handling Cover image of the blog
        if (coverImage != null && !coverImage.isEmpty()) {
            fileName = UUID.randomUUID().toString().substring(0, 8);
            url = fileStorageService.uploadFile(coverImage, "cover_images", fileName);
        }

        // Making set of tags from tag ids
        Set<Tag> tags = request.getTags().stream().map(tagId -> {
            return tagRepository.findById(tagId).orElseThrow(() -> new ResourceNotFoundException("Tag not found with ID : " + tagId));
        }).collect(Collectors.toSet());

        Blog blog = Blog.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .author(userService.currentUser())
                .coverImageUrl(url)
                .cloudinaryImagePublicId(fileName)
                .tags(tags)
                .build();
        Blog savedBlog = blogRepository.save(blog);

        // Saved in elasticsearch repository
        BlogDocument document = new BlogDocument(savedBlog);
        BlogDocument save = blogSearchRepository.save(document);

        try {
            return blogMapper.toDto(savedBlog);
        } catch (DataIntegrityViolationException e) {
            throw new ResourceConflictException("User data violates database constraints");
        }

    }

    @Override
    public BlogResponse updateBlog(String id, UpdateBlogRequest request, MultipartFile coverImage) {
        Blog blog = blogRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Blog not found in database with ID : " + id));
        fileStorageService.deleteFile("code_with_coffee/cover_images/" + blog.getCloudinaryImagePublicId());

        String url = null;
        String fileName = null;
        if (coverImage != null && !coverImage.isEmpty()) {
            fileName = UUID.randomUUID().toString().substring(0, 8);
            url = fileStorageService.uploadFile(coverImage, "cover_images", fileName);
        }

        Set<Tag> tags = request.getTags().stream().map(tagId -> {
            return tagRepository.findById(tagId).orElseThrow(() -> new ResourceNotFoundException("Tag not found with ID : " + tagId));
        }).collect(Collectors.toSet());

        blog.setTitle(request.getTitle());
        blog.setContent(request.getContent());
        blog.setCoverImageUrl(url);
        blog.setCloudinaryImagePublicId(fileName);
        blog.setTags(tags);

        // Saved in elasticsearch repository
        BlogDocument document = blogSearchRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Blog not found in elasticsearch with ID : " + id));
        document.setTitle(blog.getTitle());
        document.setTags(blog.getTags().stream().map(Tag::getTagName).collect(Collectors.toSet()));
        document.setContent(blog.getContent());
        blogSearchRepository.save(document);

        try {
            return blogMapper.toDto(blogRepository.save(blog));
        } catch (DataIntegrityViolationException e) {
            throw new ResourceConflictException("User data violates database constraints");
        }
    }

    @Override
    @Transactional
    public void deleteBlog(String id, String userId) {
        Blog blog = blogRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Blog not found in database with ID : " + id));
        BlogDocument document = blogSearchRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Blog not found in elasticsearch with ID : " + id));

        if (blog.getCloudinaryImagePublicId() != null) {
            fileStorageService.deleteFile(blog.getCloudinaryImagePublicId());
        }

        for (Tag tag : blog.getTags()) {
            tag.getBlogs().remove(blog);
        }
        blog.getTags().clear();

        blogSearchRepository.delete(document);

        commentRepository.deleteByBlogId(id);
        blogRepository.delete(blog);

    }

    @Override
    public BlogResponse getBlogById(String id) {
        Blog blog = blogRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Blog not found in database with ID : " + id));
        return blogMapper.toDto(blog);
    }

    @Override
    public Page<BlogResponse> getAllBlogs(Pageable pageable) {
        Page<Blog> blogPage = blogRepository.findAll(pageable);
        return blogPage.map(blog -> blogMapper.toDto(blog));
    }
}
