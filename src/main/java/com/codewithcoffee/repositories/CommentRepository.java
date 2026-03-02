package com.codewithcoffee.repositories;

import com.codewithcoffee.entities.Blog;
import com.codewithcoffee.entities.Comment;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment,String> {
    List<Comment> findByBlog(Blog blog);

    @Modifying
    @Transactional
    @Query(nativeQuery = true,value = "DELETE FROM comment WHERE blog_id = :id")
    void deleteByBlogId(@Param("id") String id);
}
