package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.Story;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.StoryRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class OtherUserProfileController {

    @Autowired
    UserRepository userRepository;

    @Autowired
    PostRepository postRepository;

    @Autowired
    StoryRepository storyRepository;

    @GetMapping("/{userId}/profile")
    public String myProfilePage(Model model, @AuthenticationPrincipal DefaultOidcUser principal, @PathVariable Long userId) {
        String email = (String) principal.getAttributes().get("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        User profileUser = userRepository.findById(userId).orElseThrow();

        List<Post> userPosts = postRepository.findByUserId(userId);
        if (currentUser.getId() != null && currentUser.getId().equals(userId)) {
            return "redirect:/myprofile";
        }
        model.addAttribute("profileUser", profileUser);
        model.addAttribute("userPosts", userPosts);

    return "otherUsersPage";
    }
}
