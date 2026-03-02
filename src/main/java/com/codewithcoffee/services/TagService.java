package com.codewithcoffee.services;

import com.codewithcoffee.dto.tag.MergeTagRequest;
import com.codewithcoffee.entities.Tag;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface TagService {
    public Tag createTag(String tagName) throws Exception;

    public void deleteTag(String id);

    public List<Tag> getAllTags();

    public List<Tag> getTop5TagsByPrefix(String prefix);

    public Tag mergerSimilarTags(MergeTagRequest request);

}
