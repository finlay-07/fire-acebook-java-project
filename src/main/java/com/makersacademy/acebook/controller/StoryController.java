package com.makersacademy.acebook.controller;
import java.nio.file.*;
import java.util.*;
import java.io.IOException;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import com.makersacademy.acebook.model.*;
import com.makersacademy.acebook.repository.*;
import net.minidev.json.JSONUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;

import javax.imageio.ImageIO;
@Controller
public class StoryController {

    @Autowired
    UserRepository userRepository;
    @Autowired
    StoryRepository storyRepository;


    @GetMapping("/story/new")
    public String ShowingCreateStory (Model model, @AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        model.addAttribute("currentUser", currentUser);
        return "stories/createStory";
    }

    @PostMapping("/story/new")
    public RedirectView CreatingStory (@AuthenticationPrincipal OAuth2User principal, @ModelAttribute Story story,
                                       @RequestParam(value = "mediaFile", required = false) MultipartFile mediaFile,
                                       @RequestParam(value = "text", required = false) String text,
                                       @RequestParam(value = "backgroundColour", required = false) String backgroundColour) throws IOException {
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        story.setUser(currentUser);
        if (mediaFile != null && !mediaFile.isEmpty() || story.getText() != null && !story.getText().trim().isEmpty() ) {
            if (mediaFile != null && !mediaFile.isEmpty()) {
                mediaFile.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
                
            }
        } else {
            return new RedirectView("/story/new");
        }

        return new RedirectView("/posts");
    }

//    @GetMapping("/{userId}/story")
//    public String index() {
//
//    }

}
