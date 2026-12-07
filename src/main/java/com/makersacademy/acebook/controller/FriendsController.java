package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Friendship;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.FriendshipRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.view.RedirectView;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class FriendsController {

    @Autowired
    UserRepository userRepository;

    @Autowired
    FriendshipRepository friendshipRepository;

    @GetMapping("/friends")
    public String index(Model model, @AuthenticationPrincipal OAuth2User principal) {
        // get the current user logged in
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();

        List<User> peopleToAdd = new ArrayList<>();

        for (User user : userRepository.findAll()) {
            // skip the current user
            if (user.getId().equals(currentUser.getId())) {
                continue;
            }

            // skip anyone that are already friends with user
            if (friendshipRepository.existsByUserAndFriend(currentUser, user)) {
                continue;
            }

            peopleToAdd.add(user);
        }


        model.addAttribute("otherUsers", peopleToAdd);
        return "friends/index";
    }

    @PostMapping("/friends/{friendId}")
    public RedirectView addFriend(@PathVariable Long friendId, @AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        User friend = userRepository.findById(friendId).orElseThrow();

        // friendship is saved both ways so that user's show up as friends for each other
        friendshipRepository.save(new Friendship(currentUser, friend));
        friendshipRepository.save(new Friendship(friend, currentUser));
        return new RedirectView("/friends");
    }

    @PostMapping("/friends/{friendId}/remove")
    public RedirectView removeFriend(@PathVariable Long friendId, @AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        User friend = userRepository.findById(friendId).orElseThrow();

        // delete the friendship both ways
        friendshipRepository.deleteAll(friendshipRepository.findByUserAndFriend(currentUser, friend));
        friendshipRepository.deleteAll(friendshipRepository.findByUserAndFriend(friend, currentUser));

        return new RedirectView("/myprofile");
    }

}


