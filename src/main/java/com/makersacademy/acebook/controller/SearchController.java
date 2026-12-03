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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.List;

@Controller
public class SearchController {

    @Autowired
    PostRepository postRepository;

    @Autowired
    LikesRepository likesRepository;

    @Autowired
    UserRepository userRepository;

    @GetMapping("/search")
    public ModelAndView search(@RequestParam(defaultValue = "") String keyword, @RequestParam(defaultValue = "") String username, @AuthenticationPrincipal OAuth2User principal) {
        String strippedKeyword = keyword.strip();
        String strippedUsername = username.strip();
        ModelAndView modelAndView = new ModelAndView("searchResults");
        if (strippedKeyword.isEmpty() && strippedUsername.isEmpty()) {
            modelAndView.addObject("message", "No results found");
            return modelAndView;
        }
            List<Post> results = postRepository.searchPosts(strippedKeyword, strippedUsername);
            User currentUser = userRepository.findUserByUsername(principal.getAttribute("email")).orElseThrow();
        modelAndView.addObject("userLikes", likesRepository.findByUserId(currentUser.getId()));
        HashMap<Long, Long> likeCounts = new HashMap<>();
        for (Post post : results) {
            likeCounts.put(post.getId(), likesRepository.countByPostId(post.getId()));
        }
        int count = results.size();
        modelAndView.addObject("likeCounts", likeCounts);
            modelAndView.addObject("searchResults", results);
            modelAndView.addObject("keyword", keyword);
            modelAndView.addObject("username", strippedUsername);
            modelAndView.addObject("users", userRepository.findAll());
            modelAndView.addObject("numOfResults", count);
            return modelAndView;
        }
    }
