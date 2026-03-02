package com.codewithcoffee.services.impl;

import com.codewithcoffee.dto.tag.MergeTagRequest;
import com.codewithcoffee.entities.Blog;
import com.codewithcoffee.entities.BlogDocument;
import com.codewithcoffee.entities.Tag;
import com.codewithcoffee.exceptions.ResourceNotFoundException;
import com.codewithcoffee.repositories.BlogRepository;
import com.codewithcoffee.repositories.BlogSearchRepository;
import com.codewithcoffee.repositories.TagRepository;
import com.codewithcoffee.services.BlogService;
import com.codewithcoffee.services.TagService;
import jakarta.transaction.Transactional;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TagServiceImpl implements TagService {

    public final TagRepository tagRepository;

    public final BlogRepository blogRepository;

    public final BlogSearchRepository blogSearchRepository;

    public TagServiceImpl(TagRepository tagRepository,BlogRepository blogRepository, BlogSearchRepository blogSearchRepository) {
        this.tagRepository = tagRepository;
        this.blogRepository = blogRepository;
        this.blogSearchRepository = blogSearchRepository;
    }

    @Override
    public Tag createTag(String tagName) throws Exception {
        if (tagName.isBlank()) {
            throw new Exception("Tag name is required.");
        }

        List<Tag> tags = getAllTags();
        LevenshteinDistance distance = new LevenshteinDistance(2);

        for (Tag tag : tags) {
            int dis = distance.apply(tag.getTagName(), tagName);
            if (dis != -1) return tag;
        }

        return tagRepository.save(Tag.builder().tagName(tagName).slug(tagName.toLowerCase()).build());
    }

    @Override
    @Transactional
    public void deleteTag(String id) {
        Tag tag = tagRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tag not found with id : " + id));

        for (Blog blog : tag.getBlogs()) {
            blog.getTags().remove(tag);
            Blog updatedBlog = blogRepository.save(blog);

            BlogDocument document = blogSearchRepository.findById(updatedBlog.getId()).orElseThrow(() -> new ResourceNotFoundException("Blog not found in elasticsearch with ID : " + id));
            document.setTitle(updatedBlog.getTitle());
            document.setTags(updatedBlog.getTags().stream().map(Tag::getTagName).collect(Collectors.toSet()));
            document.setContent(updatedBlog.getContent());
            blogSearchRepository.save(document);
        }

        tagRepository.delete(tag);
    }

    @Override
    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

    @Override
    public List<Tag> getTop5TagsByPrefix(String prefix) {
        return tagRepository.findTop5TagsByPrefix(prefix);
    }

    @Override
    @Transactional
    public Tag mergerSimilarTags(MergeTagRequest request) {
        String targetTagId = request.getTargetTagId();
        Tag targetTag = tagRepository.findById(targetTagId).orElseThrow(() -> new ResourceNotFoundException("Tag not found with id : " + targetTagId));

        request.getSourceTagIds().forEach((id) -> {

            Tag sourceTag = tagRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tag not found with id : " + id));
            List<Blog> blogs = blogRepository.findAllBlogsByTagId(id);

            for (Blog blog : blogs) {
                blog.getTags().add(targetTag);
                blog.getTags().remove(sourceTag);
                Blog updatedBlog = blogRepository.save(blog);

                BlogDocument document = blogSearchRepository.findById(updatedBlog.getId()).orElseThrow(() -> new ResourceNotFoundException("Blog not found in elasticsearch with ID : " + id));
                document.setTitle(updatedBlog.getTitle());
                document.setTags(updatedBlog.getTags().stream().map(Tag::getTagName).collect(Collectors.toSet()));
                document.setContent(updatedBlog.getContent());
                blogSearchRepository.save(document);
            }

            tagRepository.delete(sourceTag);
        });

        return targetTag;
    }

}
