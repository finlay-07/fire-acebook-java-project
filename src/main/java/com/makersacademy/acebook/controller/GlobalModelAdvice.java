package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.MessageRepository;
import com.makersacademy.acebook.repository.NotificationRepository;
import com.makersacademy.acebook.repository.StoryRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDateTime;
import java.util.List;

@ControllerAdvice
public class GlobalModelAdvice {

private final UserRepository userRepository;
private final NotificationRepository notificationRepository;
private final MessageRepository messageRepository;

public GlobalModelAdvice(UserRepository userRepository,
        NotificationRepository notificationRepository,
        MessageRepository messageRepository) {
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.messageRepository = messageRepository;
}

@ModelAttribute
        public void addUnreadCounts(Model model, @AuthenticationPrincipal OAuth2User principal) {
        long unreadCount = 0;
        long unreadMessageCount = 0;

            if (principal != null) {
                String email = principal.getAttribute("email");
                if (email != null) {
                    User currentUser = userRepository.findUserByUsername(email).orElse(null);
                    if (currentUser != null) {
                        model.addAttribute("currentUser", currentUser);
                        unreadCount = notificationRepository
                                .countByRecipientIdAndReadFalse(currentUser.getId());
                        unreadMessageCount = messageRepository.countByRecipientIdAndSeenFalse(currentUser.getId());
                    }
                }
            }

model.addAttribute("unreadCount", unreadCount);
model.addAttribute("unreadMessageCount", unreadMessageCount);
}
    @Autowired
    StoryRepository storyRepository;

    @ModelAttribute("currentUserHasStory")
    public boolean currentUserHasStory(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) return false;
        String email = principal.getAttribute("email");
        return userRepository.findUserByUsername(email)
                .map(user -> storyRepository.existsByUserAndExpiresAtAfter(user, LocalDateTime.now()))
                .orElse(false);
    }
}
