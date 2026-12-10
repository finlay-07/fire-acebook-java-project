package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Block;
import com.makersacademy.acebook.model.Friendship;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.BlockRepository;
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


    @Autowired
    BlockRepository blockRepository;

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
            // skip anyone the user is already friends with or has sent a request to
            if (friendshipRepository.existsByUserAndFriend(currentUser, user)) {
                continue;

            }

            // skip anyone who has sent the current user a request
            if (friendshipRepository.existsByUserAndFriend(user, currentUser)) {
                continue;
            }

            // skip anyone the current user has blocked
            if (blockRepository.existsByBlockerAndBlocked(currentUser, user)) {
                continue;
            }

            // skip anyone who has blocked the current user
            if (blockRepository.existsByBlockerAndBlocked(user, currentUser)) {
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

        // send a friend request
        friendshipRepository.save(new Friendship(currentUser, friend, "pending"));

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
    @PostMapping("/friends/{friendId}/accept")
    public RedirectView acceptFriend(@PathVariable Long friendId, @AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        User friend = userRepository.findById(friendId).orElseThrow();

        // mark their request as accepted
        for (Friendship request : friendshipRepository.findByUserAndFriend(friend, currentUser)) {
            request.setStatus("accepted");
            friendshipRepository.save(request);
        }

        // save it the other way too so it works both ways
        friendshipRepository.save(new Friendship(currentUser, friend, "accepted"));

        return new RedirectView("/myprofile");
    }

    @PostMapping("/friends/{friendId}/decline")
    public RedirectView declineFriend(@PathVariable Long friendId, @AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        User friend = userRepository.findById(friendId).orElseThrow();

        // delete their request
        friendshipRepository.deleteAll(friendshipRepository.findByUserAndFriend(friend, currentUser));

        return new RedirectView("/myprofile");
    }
    @PostMapping("/block/{userId}")
    public RedirectView blockUser(@PathVariable Long userId, @AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        User userToBlock = userRepository.findById(userId).orElseThrow();

        // remove any friendship or friend request between them
        friendshipRepository.deleteAll(friendshipRepository.findByUserAndFriend(currentUser, userToBlock));
        friendshipRepository.deleteAll(friendshipRepository.findByUserAndFriend(userToBlock, currentUser));

        // save the block
        blockRepository.save(new Block(currentUser, userToBlock));

        return new RedirectView("/myprofile");
    }

    @PostMapping("/block/{userId}/unblock")
    public RedirectView unblockUser(@PathVariable Long userId, @AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        User blockedUser = userRepository.findById(userId).orElseThrow();

        // delete the block
        blockRepository.deleteAll(blockRepository.findByBlockerAndBlocked(currentUser, blockedUser));

        return new RedirectView("/myprofile");
    }
}




