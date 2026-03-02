package com.codewithcoffee.dto.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateCommentRequest {
    @NotBlank
    @Size(max = 1000,message = "Comment must not exceed 1000 characters")
    private String content;
}
