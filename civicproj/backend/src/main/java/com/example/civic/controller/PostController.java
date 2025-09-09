package com.example.civic.controller;

import com.example.civic.model.*;
import com.example.civic.repository.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostController {
    private final PostRepository postRepo;
    private final UserRepository userRepo;
    private final DepartmentRepository deptRepo;
    private final CommentRepository commentRepo;
    private final LikeRepository likeRepo;

    public PostController(PostRepository postRepo, UserRepository userRepo,
                          DepartmentRepository deptRepo, CommentRepository commentRepo,
                          LikeRepository likeRepo) {
        this.postRepo = postRepo;
        this.userRepo = userRepo;
        this.deptRepo = deptRepo;
        this.commentRepo = commentRepo;
        this.likeRepo = likeRepo;
    }

    @PostMapping
    public Post createPost(@RequestParam Long userId,
                           @RequestParam Long departmentId,
                           @RequestBody Post post) {
        User user = userRepo.findById(userId).orElseThrow();
        Department dept = deptRepo.findById(departmentId).orElseThrow();
        post.setUser(user);
        post.setDepartment(dept);
        return postRepo.save(post);
    }

    @GetMapping
    public List<Post> getPosts(@RequestParam(required = false) String department,
                               @RequestParam(required = false) String location) {
        if (department != null) return postRepo.findByDepartmentName(department);
        if (location != null) return postRepo.findByLocation(location);
        return postRepo.findAll();
    }

    @PostMapping("/{postId}/comment")
    public Comment addComment(@PathVariable Long postId,
                              @RequestParam Long userId,
                              @RequestBody String text) {
        User user = userRepo.findById(userId).orElseThrow();
        Post post = postRepo.findById(postId).orElseThrow();
        Comment comment = new Comment();
        comment.setText(text);
        comment.setUser(user);
        comment.setPost(post);
        return commentRepo.save(comment);
    }

    @PostMapping("/{postId}/like")
    public String likePost(@PathVariable Long postId, @RequestParam Long userId) {
        User user = userRepo.findById(userId).orElseThrow();
        Post post = postRepo.findById(postId).orElseThrow();
        Like like = new Like();
        like.setUser(user);
        like.setPost(post);
        likeRepo.save(like);
        return "Liked!";
    }

    @GetMapping("/{postId}/likes")
    public long countLikes(@PathVariable Long postId) {
        return likeRepo.countByPostId(postId);
    }

    @PostMapping("/{postId}/view")
    public Post markHeadViewed(@PathVariable Long postId, @RequestParam Long headId) {
        Post post = postRepo.findById(postId).orElseThrow();
        User head = userRepo.findById(headId).orElseThrow();

        if (!head.getRole().equals(Role.HEAD) ||
            post.getDepartment() == null ||
            !post.getDepartment().getHead().getId().equals(head.getId())) {
            throw new RuntimeException("User is not the head of this department");
        }

        post.setHeadViewed(true);
        post.setHeadViewedAt(LocalDateTime.now());
        return postRepo.save(post);
    }
}
