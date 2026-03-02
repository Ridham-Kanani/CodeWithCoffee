package com.codewithcoffee.repositories;

import com.codewithcoffee.entities.Blog;
import com.codewithcoffee.entities.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TagRepository extends JpaRepository<Tag,String> {

    @Query(value = "SELECT * FROM tag WHERE LOWER(tag_name) LIKE LOWER(CONCAT('%', :prefix, '%')) LIMIT 5", nativeQuery = true)
    List<Tag> findTop5TagsByPrefix(@Param("prefix") String prefix);

}
