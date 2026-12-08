package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.*;
import com.makersacademy.acebook.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Objects;

@Controller
public class SavesController {
    @Autowired
    UserRepository userRepository;

    @Autowired
    SavesRepository savesRepository;

    @Autowired
    PostRepository postRepository;

    @Autowired
    NotificationRepository notificationRepository;

    @PostMapping("/posts/saves")
    public RedirectView create(Save save, @AuthenticationPrincipal OAuth2User principal) {
        // finding the email
        String email = principal.getAttribute("email");

        // seeing if user exists in the repository
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();

        // something with the model
        save.setUserId(currentUser.getId());

        // checking already in the likes database
        if (savesRepository.existsByUserIdAndPostId(currentUser.getId(), save.getPostId())) {

            // creating a new save, finding current userId and PostId
            Save existingSave = savesRepository.findByUserIdAndPostId(currentUser.getId(), save.getPostId())
                    .orElseThrow();

            // deleting the save as now been unsaved
            savesRepository.delete(existingSave);
        } else {
            savesRepository.save(save);
            //notification
            Post post = postRepository.findById(save.getPostId()).orElseThrow();
            Long creatorId = post.getUser().getId(); // this is getting the creator id
            if (!Objects.equals(creatorId, currentUser.getId())) {
                Notification notification = new Notification();
                notification.setCauserId(currentUser.getId()); // the user who caused the notification
                notification.setPostId(post.getId()); // making sure the id matches the id of the post
                notification.setRecipientId(creatorId); //the person who owns the post
                notification.setType("save"); // this is a like method
                notification.setRead(false); // setting is read to false because user wont have red yet
                notificationRepository.save(notification);
            }

        }

        return new RedirectView("/posts");
    }
}
