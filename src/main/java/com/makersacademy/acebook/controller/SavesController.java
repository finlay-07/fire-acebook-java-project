package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Likes;
import com.makersacademy.acebook.model.Save;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.LikesRepository;
import com.makersacademy.acebook.repository.SavesRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class SavesController {
    @Autowired
    UserRepository userRepository;

    @Autowired
    SavesRepository savesRepository;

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
        }

        return new RedirectView("/posts");
    }
}
