package com.codewithcoffee.repositories;

import com.codewithcoffee.entities.Blog;
import com.codewithcoffee.entities.BlogDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BlogSearchRepository extends ElasticsearchRepository<BlogDocument, String> {
    @Query("{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"title^3\", \"content^2\",\"tags\"], \"type\": \"best_fields\", \"fuzziness\": \"AUTO\"}}")
    Page<BlogDocument> findByMultiFieldSearch(String query, Pageable pageable);

}

