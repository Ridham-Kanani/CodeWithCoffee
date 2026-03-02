package com.codewithcoffee.controllers;

import com.codewithcoffee.dto.tag.MergeTagRequest;
import com.codewithcoffee.dto.tag.TagResponse;
import com.codewithcoffee.entities.Tag;
import com.codewithcoffee.exceptions.payload.ApiPayload;
import com.codewithcoffee.helper.TagMapper;
import com.codewithcoffee.services.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/tags")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Tags For Blog APIs", description = "Tags for blog post")
public class TagController {

    @Autowired
    private TagService tagService;

    @PostMapping("/create")
    public ResponseEntity<?> createTag(@RequestParam("tagName") String tagName) throws Exception {
        Tag tag = tagService.createTag(tagName);

        ApiPayload<?> response = ApiPayload.builder()
                .data(TagMapper.toDto(tag))
                .message("Tag Created successfully")
                .status(HttpStatus.CREATED.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteTag(@RequestParam("id") String id) {
        tagService.deleteTag(id);
        ApiPayload<?> response = ApiPayload.builder()
                .data(null)
                .message("Tag Deleted successfully")
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getAllTags() {
        Set<TagResponse> tags = tagService.getAllTags().stream().map(TagMapper::toDto).collect(Collectors.toSet());
        ApiPayload<?> response = ApiPayload.builder()
                .data(tags)
                .message("Tag fetched successfully")
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/suggest")
    public ResponseEntity<?> getTop5TagByPrefix(@RequestParam("q") String prefix) {
        Set<TagResponse> suggestions = tagService.getTop5TagsByPrefix(prefix).stream().map(TagMapper::toDto).collect(Collectors.toSet());
        ApiPayload<?> response = ApiPayload.builder()
                .data(suggestions)
                .message("Tag fetched successfully")
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/merge")
    public ResponseEntity<?> mergerSimilarTags(@RequestBody MergeTagRequest request) {
        Tag tag = tagService.mergerSimilarTags(request);
        TagResponse tagResponse = TagMapper.toDto(tag);
        ApiPayload<?> response = ApiPayload.builder()
                .data(tagResponse)
                .message("All tag merged in data.")
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }
}
