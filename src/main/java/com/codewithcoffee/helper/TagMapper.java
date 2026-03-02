package com.codewithcoffee.helper;

import com.codewithcoffee.dto.tag.TagResponse;
import com.codewithcoffee.entities.Tag;
import org.springframework.stereotype.Component;

@Component
public class TagMapper {

    public static TagResponse toDto(Tag tag) {
        TagResponse response = new TagResponse();
        response.setId(tag.getId());
        response.setTagName(tag.getTagName());
        response.setSlug(tag.getSlug());
        return response;
    }
}
