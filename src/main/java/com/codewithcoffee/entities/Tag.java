package com.codewithcoffee.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Tag {
    @Id
    private String Id;
    private String tagName;
    private String slug;

    @ManyToMany(mappedBy = "tags")
    private Set<Blog> blogs = new HashSet<>();

    @PrePersist
    public void onCreate() {
        if (this.getId() == null) {
            this.setId(UUID.randomUUID().toString());
        }
    }

//    @PreRemove
//    private void removeTagFromBlog() {
//        for (Blog blog: blogs) {
//            blog.getTags().remove(this);
//        }
//    }
}
