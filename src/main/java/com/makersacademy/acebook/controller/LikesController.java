package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.CommentLike;
import com.makersacademy.acebook.model.Likes;
import com.makersacademy.acebook.model.Notification;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentLikesRepository;
import com.makersacademy.acebook.repository.LikesRepository;
import com.makersacademy.acebook.repository.NotificationRepository;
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
import java.util.Objects;

@Controller
public class LikesController {

    @Autowired
    UserRepository userRepository;

    @Autowired
    LikesRepository likesRepository;

    @Autowired
    CommentLikesRepository commentLikesRepository;
    @Autowired
    PostRepository postRepository;

    @Autowired
    NotificationRepository notificationRepository;

    @PostMapping("/posts/posts")
    public RedirectView create(Likes like, @AuthenticationPrincipal OAuth2User principal, RedirectAttributes redirectAttributes) {

        String email = principal.getAttribute("email");

        User currentUser = userRepository.findUserByUsername(email).orElseThrow();

        like.setUserId(currentUser.getId());

        if (likesRepository.existsByUserIdAndPostId(currentUser.getId(), like.getPostId())) {

            Likes existingLike = likesRepository.findByUserIdAndPostId(currentUser.getId(), like.getPostId()).orElseThrow();
            likesRepository.delete(existingLike);

        } else {

            likesRepository.save(like);
            // this part is for the notifications
            Post post = postRepository.findById(like.getPostId()).orElseThrow(); // this is getting the post
            // this code is now creating the notification
            Long creatorId = post.getUser().getId(); // this is getting the creator id
            if (!Objects.equals(creatorId, currentUser.getId())) {
                Notification notification = new Notification();
                notification.setCauserId(currentUser.getId()); // the user who caused the notification
                notification.setPostId(post.getId()); // making sure the id matches the id of the post
                notification.setRecipientId(creatorId); //the person who owns the post
                notification.setType("like"); // this is a like method
                notification.setRead(false); // setting is read to false because user wont have red yet
                notificationRepository.save(notification);
            }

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
