package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Likes;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;


@Controller
public class LikesController {

    @Autowired
    PostRepository postRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    LikesRepository likesRepository;

    @GetMapping("/posts_likes")
    public String index(Model model) {
        Iterable<Post> posts = postRepository.findAll();

        model.addAttribute("posts", posts);
        model.addAttribute("post", new Post());
        return "/posts/posts_likes";
    }




    @PostMapping("/posts/posts_likes")
    public RedirectView create(Likes like, @AuthenticationPrincipal OAuth2User principal,
                               RedirectAttributes redirectAttributes) {
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        like.setUser_id(Math.toIntExact(currentUser.getId()));
        like.setLikes(true);
        likesRepository.save(like);
        redirectAttributes.addFlashAttribute("successMessage", "Like is successful!");
        return new RedirectView("/posts_likes");

    }






}
