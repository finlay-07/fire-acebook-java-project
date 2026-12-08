    package com.makersacademy.acebook.controller;

    import com.makersacademy.acebook.model.User;
    import com.makersacademy.acebook.repository.UserRepository;
    import com.makersacademy.acebook.service.CloudinaryService;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.security.core.context.SecurityContextHolder;
    import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
    import org.springframework.web.bind.annotation.*;
    import org.springframework.web.servlet.view.RedirectView;
    import org.springframework.web.servlet.mvc.support.RedirectAttributes;

    @RestController
    public class UsersController {
        @Autowired
        UserRepository userRepository;

        @Autowired
        private CloudinaryService cloudinaryService;

        @GetMapping("/users/after-login")
        public RedirectView afterLogin(RedirectAttributes redirectAttributes) {
            DefaultOidcUser principal = (DefaultOidcUser) SecurityContextHolder
                    .getContext()
                    .getAuthentication()
                    .getPrincipal();

            String username = (String) principal.getAttributes().get("email");
            String name = (String) principal.getAttributes().get("name");
            User user = userRepository
                    .findUserByUsername(username)
                    .orElseGet(() -> userRepository.save(new User(username, name)));
            if ((user.getName() == null || user.getName().isBlank()) && name != null) {
                user.setName(name);
            }

            userRepository.save(user);

            // survives exactly one redirect, so it's only there on the first /posts load after login
            redirectAttributes.addFlashAttribute("justLoggedIn", true);

            return new RedirectView("/posts");
        }
    }
