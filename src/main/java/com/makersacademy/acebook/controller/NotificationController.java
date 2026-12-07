package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Notification;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.NotificationRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class NotificationController {
    @Autowired
    UserRepository userRepository;

    @Autowired
    NotificationRepository notificationRepository;

    @GetMapping("/notifications")
    public ModelAndView notifications(@AuthenticationPrincipal OAuth2User principal){
        // Retrieve the currently logged-in user
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        // Retrieve the user's notifications
        ModelAndView modelAndView = new ModelAndView("notifications");

        // Creating the HashMaps
        Map<Long, String> usernames = new HashMap<>();

        List<Notification> userNotifications = notificationRepository.findByRecipientIdOrderByCreatedAtDesc((currentUser.getId()));
        for (Notification notification: userNotifications){
            User causer = userRepository.findById(notification.getCauserId()).orElseThrow();
            usernames.put(notification.getCauserId(), causer.getUsername());
        }

        long unreadCount = notificationRepository.countByRecipientIdAndReadFalse(currentUser.getId());
        modelAndView.addObject("notifications", userNotifications);
        modelAndView.addObject("usernames", usernames);
        modelAndView.addObject("notifications", userNotifications);
        modelAndView.addObject("unreadCount", unreadCount);
        return modelAndView;
    }

    @PostMapping("/notifications/read/{id}")
    public RedirectView markAsRead(@PathVariable Long id, @AuthenticationPrincipal OAuth2User principal) {
        // Retrieve the currently logged-in user
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        Long currentUserId = currentUser.getId();

        Notification notification = notificationRepository.findByIdAndRecipientId(id, currentUserId).orElseThrow();
        notification.setRead(true);
        notificationRepository.save(notification);
        return new RedirectView("/posts/jump/" + notification.getPostId());
    }

    @PostMapping("/notifications/read-all")
    public RedirectView markAllAsRead(@AuthenticationPrincipal OAuth2User principal) {
        // Retrieve the currently logged-in user
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        Long currentUserId = currentUser.getId();

        List<Notification> unreadNotifications = notificationRepository.findAllByRecipientIdAndReadFalse(currentUserId);

        for (Notification notification : unreadNotifications) {
            notification.setRead(true);
        }

        notificationRepository.saveAll(unreadNotifications);

        return new RedirectView("/notifications");
    }
}
