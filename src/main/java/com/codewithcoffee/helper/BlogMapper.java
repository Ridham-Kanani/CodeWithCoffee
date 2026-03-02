package com.codewithcoffee.helper;

import com.codewithcoffee.dto.blog.BlogResponse;
import com.codewithcoffee.dto.tag.TagResponse;
import com.codewithcoffee.entities.Blog;
import com.codewithcoffee.entities.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class BlogMapper {

    public BlogResponse toDto(Blog blog) {

        Set<TagResponse> tagResponses = blog.getTags().stream().map(TagMapper::toDto).collect(Collectors.toSet());

        return BlogResponse.builder()
                .id(blog.getId())
                .title(blog.getTitle())
                .content(blog.getContent())
                .coverImageUrl(blog.getCoverImageUrl())
                .authorName(blog.getAuthor().getUsername())
                .likeCount(blog.getLikeCount())
                .createdAt(blog.getCreatedAt())
                .updatedAt(blog.getUpdatedAt())
                .tags(tagResponses)
                .build();
    }
}
