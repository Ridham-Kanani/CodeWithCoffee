package com.codewithcoffee.dto.blog;

import com.codewithcoffee.dto.tag.TagResponse;
import com.codewithcoffee.entities.Tag;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BlogResponse {
    private String id;
    private String title;
    private String content;
    private String coverImageUrl;
    private String authorName;
    private Long likeCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Set<TagResponse> tags = new HashSet<>();
}
