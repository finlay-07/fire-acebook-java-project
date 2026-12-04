package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.CommentLike;
import com.makersacademy.acebook.model.Likes;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentLikesRepository;
import com.makersacademy.acebook.repository.LikesRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class LikesController {

    @Autowired
    UserRepository userRepository;

    @Autowired
    LikesRepository likesRepository;

    @Autowired
    CommentLikesRepository commentLikesRepository;

//    @GetMapping("/posts")
//    public String index(
//            Model model,
//            @AuthenticationPrincipal OAuth2User principal) {
//
//        Iterable<Post> posts = postRepository.findAll();
//
//        String email = principal.getAttribute("email");
//
//        User currentUser = userRepository
//                .findUserByUsername(email)
//                .orElseThrow();
//
//        List<Likes> userLikes =
//                likesRepository.findByUserId(currentUser.getId());
//
//        HashMap<Long, Long> likeCounts = new HashMap<>();
//        for (Post post : posts) {
//            Long count = likesRepository.countByPostId(post.getId());
//            likeCounts.put(post.getId(), count);
//        }
//        model.addAttribute("posts", posts);
//        model.addAttribute("userLikes", userLikes);
//        model.addAttribute("likeCounts", likeCounts);
//
//        return "posts/index";
//    }

    @PostMapping("/posts/posts")
    public RedirectView create(
            Likes like,
            @AuthenticationPrincipal OAuth2User principal,
            RedirectAttributes redirectAttributes) {

        String email = principal.getAttribute("email");

        User currentUser = userRepository
                .findUserByUsername(email)
                .orElseThrow();

        like.setUserId(currentUser.getId());

        if (likesRepository.existsByUserIdAndPostId(
                currentUser.getId(),
                like.getPostId())) {

            Likes existingLike = likesRepository
                    .findByUserIdAndPostId(
                            currentUser.getId(),
                            like.getPostId())
                    .orElseThrow();

            likesRepository.delete(existingLike);
        } else {
            likesRepository.save(like);
        }

        return new RedirectView("/posts");
    }

    // Like or unlike a comment (clicking again removes the like)
    @PostMapping("/comments/like")
    public RedirectView toggleCommentLike(
            @RequestParam Long commentId,
            @AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        User currentuser = userRepository.findUserByUsername(email).orElseThrow();

        commentLikesRepository
                .findByUserIdAndCommentId(currentuser.getId(), commentId)
                .ifPresentOrElse(
                        commentLikesRepository::delete, // already liked: unlike
                        () -> commentLikesRepository.save(new CommentLike(currentuser.getId(),commentId)) // not liked yet: like
                );
        return new RedirectView("/posts");
    }
}
