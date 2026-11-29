package com.example.blog;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;

    @Column(length = 20000)
    private String content;

    private String imagePath;

    private String author;

    private LocalDateTime createdAt;

    // 글을 수정한 시각 (한 번도 수정하지 않았으면 null)
    private LocalDateTime updatedAt;

    private int viewCount = 0;

    @ManyToOne
    private Category category;
}
