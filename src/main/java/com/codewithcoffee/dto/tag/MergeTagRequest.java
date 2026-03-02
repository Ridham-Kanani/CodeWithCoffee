package com.codewithcoffee.dto.tag;

import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MergeTagRequest {

    private String targetTagId;

    private Set<String> sourceTagIds = new HashSet<>();
}
