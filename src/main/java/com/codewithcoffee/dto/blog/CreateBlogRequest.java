package com.codewithcoffee.dto.blog;

import com.codewithcoffee.entities.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateBlogRequest {

    @NotBlank(message = "Title is required.")
    @Size(max = 255, message = "Title must be at most 255 characters")
    public String title;

    @NotBlank(message = "Content is required.")
    public String content;

    private Set<String> tags = new HashSet<>();
}
