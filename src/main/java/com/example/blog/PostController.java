package com.example.blog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class PostController {

    static final String DEFAULT_AUTHOR = "부동산노트"; // 블로그 필명
    private static final int PAGE_SIZE = 10;
    private static final int RELATED_COUNT = 5;
    // 정렬 순서 안정화 (createdAt, id 둘 다 DESC)
    private static final Sort LIST_SORT = Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"));

    @Autowired
    private PostService postService;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private StorageService storageService;

    @ModelAttribute("categories")
    public List<Category> getCategories() {
        return categoryRepository.findAll();
    }

    // 공유 이미지처럼 절대 주소가 필요한 곳에서 사용
    @ModelAttribute("baseUrl")
    public String getBaseUrl() {
        return ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
    }

    @GetMapping("/category/{id}")
    public String viewByCategory(@PathVariable Integer id, @RequestParam(defaultValue = "0") int page, Model model) {
        Category category = categoryRepository.findById(id).orElseThrow(PostController::notFound);
        Page<Post> postsPage = postRepository.findByCategory(category, listPage(page));
        requireExistingPage(postsPage);
        model.addAttribute("postsPage", postsPage);
        model.addAttribute("selectedCategory", category);
        return "index";
    }

    @GetMapping("/")
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Post> postsPage = postRepository.findAll(listPage(page));
        requireExistingPage(postsPage);
        model.addAttribute("postsPage", postsPage);
        return "index";
    }

    @GetMapping("/post/{id:[0-9]+}")
    public String view(@PathVariable Integer id,
                       @RequestHeader(value = "Referer", required = false) String referer,
                       Model model) {
        Post post = postService.findById(id).orElseThrow(PostController::notFound);
        postService.viewPost(post, referer);
        model.addAttribute("post", post);
        model.addAttribute("relatedPosts", relatedPosts(post));
        return "post";
    }

    // 본문 아래에 보여 줄 같은 카테고리(없으면 전체)의 최근 글
    private List<Post> relatedPosts(Post post) {
        PageRequest recent = PageRequest.of(0, RELATED_COUNT + 1, LIST_SORT);
        Page<Post> candidates = post.getCategory() != null
                ? postRepository.findByCategory(post.getCategory(), recent)
                : postRepository.findAll(recent);
        return candidates.getContent().stream()
                .filter(p -> !p.getId().equals(post.getId()))
                .limit(RELATED_COUNT)
                .collect(Collectors.toList());
    }

    @GetMapping("/prologue")
    public String prologue(Model model) {
        model.addAttribute("posts", postRepository.findAll(LIST_SORT));
        return "prologue";
    }

    @GetMapping("/post/new")
    public String newPost(Model model) {
        Post post = new Post();
        post.setAuthor(DEFAULT_AUTHOR); // 기본 작성자 설정
        model.addAttribute("post", post);
        return "form";
    }

    @PostMapping("/post")
    public String save(Post form, @RequestParam("file") MultipartFile file) {
        Post post;
        if (form.getId() == null) { // 새 게시물
            post = form;
            post.setAuthor(DEFAULT_AUTHOR);
            post.setCreatedAt(LocalDateTime.now());
        } else {
            // 기존 글은 폼에서 고칠 수 있는 항목만 바꾸고 조회수, 작성일, 작성자는 유지
            post = postService.findById(form.getId()).orElseThrow(PostController::notFound);
            post.setTitle(form.getTitle());
            post.setContent(form.getContent());
            post.setCategory(form.getCategory());
            post.setUpdatedAt(LocalDateTime.now());
        }
        String imagePath = storageService.store(file);
        if (imagePath != null) {
            post.setImagePath(imagePath);
        }
        postService.save(post);
        return "redirect:/post/" + post.getId();
    }

    @GetMapping("/post/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        model.addAttribute("post", postService.findById(id).orElse(null));
        return "form";
    }

    @PostMapping("/post/delete/{id}")
    public String delete(@PathVariable Integer id) {
        postService.deleteById(id);
        return "redirect:/";
    }

    private static PageRequest listPage(int page) {
        if (page < 0) {
            throw notFound();
        }
        return PageRequest.of(page, PAGE_SIZE, LIST_SORT);
    }

    private static void requireExistingPage(Page<Post> postsPage) {
        if (postsPage.getNumber() > 0 && postsPage.isEmpty()) {
            throw notFound();
        }
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
