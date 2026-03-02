package com.codewithcoffee.entities;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Document(indexName = "blog_index")
@Getter
@Setter
@ToString
public class BlogDocument {

    @Id
    private String blogId;

    private String title;

    private String content;

    private String authorName;

    private Set<String> tags = new HashSet<>();

    public BlogDocument() {

    }

    public BlogDocument(Blog blog) {
        this.blogId = blog.getId();
        this.title = blog.getTitle();
        this.content = blog.getContent();
        this.authorName = blog.getAuthor() != null ? blog.getAuthor().getUsername() : null;
        this.tags = blog.getTags()
                .stream()
                .map(Tag::getTagName)
                .collect(Collectors.toSet());
    }

}
