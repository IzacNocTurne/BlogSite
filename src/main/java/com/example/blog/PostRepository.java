package com.example.blog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Integer> {
    List<Post> findByCategory(Category category);
    Page<Post> findByCategory(Category category, Pageable pageable);
    List<Post> findByTitle(String title);
    List<Post> findTop5ByOrderByViewCountDescIdDesc();

    // 작성자 이름 일괄 변경 (수정일은 건드리지 않음)
    @Transactional
    @Modifying
    @Query("update Post p set p.author = :to where p.author = :from")
    int renameAuthor(@Param("from") String from, @Param("to") String to);
}
