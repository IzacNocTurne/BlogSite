package com.example.blog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    /** 이전에 쓰던 기본 작성자 이름 */
    static final String OLD_AUTHOR = "관리자";

    @Autowired
    private PostRepository postRepository;

    @Override
    public void run(String... args) {
        // 예전 글의 작성자 "관리자"를 필명으로 바꿈. 이미 바뀐 글은 그대로라 여러 번 실행돼도 안전함
        postRepository.renameAuthor(OLD_AUTHOR, PostController.DEFAULT_AUTHOR);
    }
}
