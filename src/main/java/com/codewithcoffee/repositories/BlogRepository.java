package com.codewithcoffee.repositories;

import com.codewithcoffee.entities.Blog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogRepository extends JpaRepository<Blog,String> {
    Page<Blog> findAll(Pageable pageable);

    @Query(
            value = "SELECT b.* FROM blog b " +
                    "JOIN blog_tags bt ON b.id = bt.blog_id " +
                    "WHERE bt.tag_id = :tagId",
            nativeQuery = true
    )
    List<Blog> findAllBlogsByTagId(@Param("tagId") String tagId);
}
