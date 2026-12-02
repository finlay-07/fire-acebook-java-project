package com.makersacademy.acebook.config;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    UserRepository userRepository;

    @ModelAttribute("currentUser")
    public User getCurrentUser(@AuthenticationPrincipal DefaultOidcUser principal) {
        if (principal == null) {
            return null;
        }
        String username = (String) principal.getAttributes().get("email");
        return userRepository.findUserByUsername(username).orElse(null);
    }
}
