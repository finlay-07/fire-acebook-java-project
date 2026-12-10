package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Message;
import com.makersacademy.acebook.model.Notification;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.MessageRepository;
import com.makersacademy.acebook.repository.NotificationRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.*;

@Controller
public class MessageController {
    @Autowired
    UserRepository userRepository;

    @Autowired
    MessageRepository messageRepository;


    // route for retrieving all users messages and conversations and displaying the page
    @GetMapping("/messages")
    public ModelAndView messages(@AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        // Retrieve the user's messages
        List<Message> messages = messageRepository.findAllUserMessages(currentUser.getId());
        Map<Long, User> people = new LinkedHashMap<>();
        Set<Long> unreadUsers = new HashSet<>();
        for (Message message : messages) {
            Long otherUserId = message.getSenderId().equals(currentUser.getId())
                    ? message.getRecipientId()
                    : message.getSenderId();
            User otherUser = userRepository.findById(otherUserId).orElseThrow();
            people.putIfAbsent(otherUser.getId(), otherUser);
            if (message.getRecipientId().equals(currentUser.getId()) && !message.isSeen()) {
                unreadUsers.add(message.getSenderId());
            }



        }
        ModelAndView modelAndView = new ModelAndView("messages");
        modelAndView.addObject("people", people.values());
        modelAndView.addObject("unreadUsers", unreadUsers);

        return modelAndView;

    }

    // route for displaying a particualr message conversation
    @GetMapping("/messages/{id}")
    public ModelAndView conversation(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long id){
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        User recipient = userRepository.findById(id).orElseThrow();
        List<Message> unread = messageRepository
                .findBySenderIdAndRecipientIdAndSeenFalse(id, currentUser.getId());
        unread.forEach(message -> message.setSeen(true));
        messageRepository.saveAll(unread);
        List<Message>messages = messageRepository.findConversation(currentUser.getId(), id);
        ModelAndView modelAndView = new ModelAndView("conversation");

        modelAndView.addObject("messages", messages);
        modelAndView.addObject("recipient", recipient);
        modelAndView.addObject("currentUser", currentUser);
        return modelAndView;
    }

    // route to enable sending a message
    @PostMapping("/messages/{id}")
    public String sendMessage(@PathVariable Long id,
                              @RequestParam String content,
                              @AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        User sender = userRepository.findUserByUsername(email).orElseThrow();
        User recipient = userRepository.findById(id).orElseThrow();
        // conditions for sending a message are not empty, under 200 characters, and not sending to themselves
        if (!content.isBlank() && content.length() <= 2000 && !sender.getId().equals(id)) {
            Message message = new Message();
            message.setSenderId(sender.getId());
            message.setRecipientId(recipient.getId());
            message.setContent(content.trim());
            messageRepository.save(message);
        }
        return "redirect:/messages/" + id;
    }
}