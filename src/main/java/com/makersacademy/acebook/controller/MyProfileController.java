package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.*;
import com.makersacademy.acebook.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.view.RedirectView;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Controller
public class MyProfileController {
    @Autowired
    UserRepository userRepository;

    @Autowired
    PostRepository postRepository;

    @Autowired
    LikesRepository likesRepository;

    @Autowired
    CommentRepository commentRepository;

    @Autowired
    SavesRepository savesRepository;

    @Autowired
    FriendshipRepository friendshipRepository;

    @Autowired
    StoryRepository storyRepository;

    @Autowired
    BlockRepository blockRepository;


    @GetMapping("/myprofile")
    public String myProfilePage(Model model, @AuthenticationPrincipal DefaultOidcUser principal) {
        String username = (String) principal.getAttributes().get("email");
        User user = userRepository.findUserByUsername(username).orElseThrow();

        List<Post> userPosts = postRepository.findByUserIdAndDraftFalse(user.getId());
        long totalLikes = 0;
        for (Post post : userPosts) {
            totalLikes += likesRepository.countByPostId(post.getId());
        }

        List<Post> userDrafts = postRepository.findByUserIdAndDraftTrue(user.getId());
        List<Comment> userComments = commentRepository.findByUserId(user.getId());
        List<Comment> userReceivedComments = commentRepository.findByPostUserId(user.getId());
        List<Long> likedPostIds = likesRepository.findByUserId(user.getId())
                .stream()
                .map(Likes::getPostId)
                .toList();
        Iterable<Post> userLikedPosts = postRepository.findAllById(likedPostIds);
        List<Post> userSavedPosts = savesRepository.findSavedPostsByUserId(user.getId());

        // the user's accepted friends
        List<User> friends = new ArrayList<>();
        for (Friendship friendship : friendshipRepository.findByUserAndStatus(user, "accepted")) {
            friends.add(friendship.getFriend());
        }

        // people who have sent the user a friend request
        List<User> friendRequests = new ArrayList<>();
        for (Friendship request : friendshipRepository.findByFriendAndStatus(user, "pending")) {
            friendRequests.add(request.getUser());
        }

        // Retrieve all user's stories (old and new)
        List<Story> userStories = storyRepository.findAllByUserIdOrderByCreatedAtDesc(user.getId());


        // people the user has blocked
        List<User> blockedUsers = new ArrayList<>();
        for (Block block : blockRepository.findByBlocker(user)) {
            blockedUsers.add(block.getBlocked());
        }


        model.addAttribute("user", user);
        model.addAttribute("totalLikes", totalLikes);
        model.addAttribute("userComments", userComments);
        model.addAttribute("userReceivedComments", userReceivedComments);
        model.addAttribute("userLikedPosts", userLikedPosts);
        model.addAttribute("userPosts", userPosts);
        model.addAttribute("userSavedPosts", userSavedPosts);
        model.addAttribute("friends", friends);
        model.addAttribute("userDrafts", userDrafts);
        model.addAttribute("friendRequests", friendRequests);
        model.addAttribute("userStories", userStories);

        model.addAttribute("blockedUsers", blockedUsers);
        return "myprofile";
    }

    @PostMapping("/myprofile")
    public RedirectView updateProfile(@RequestParam("avatarFile") MultipartFile file,
                                      @AuthenticationPrincipal DefaultOidcUser principal) throws IOException {
        String username = (String) principal.getAttributes().get("email");
        User user = userRepository.findUserByUsername(username).orElseThrow();


        if (file != null && !file.isEmpty()) {
            Files.createDirectories(Paths.get("uploads"));
            String filename = user.getId() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get("uploads", filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            user.setAvatarUrl("/uploads/" + filename);
            userRepository.save(user);
        }

        return new RedirectView("/myprofile");
    }

    @GetMapping("/posts/jump/{postId}")
    public RedirectView jumpToPost(@PathVariable Long postId) {
        int pageSize = 10;
        List<Post> allPosts = postRepository.findAllByOrderByIdDesc(); // match PostsController's sort order
        int index = 0;
        for (int i = 0; i < allPosts.size(); i++) {
            if (allPosts.get(i).getId().equals(postId)) {
                index = i;
                break;
            }
        }
        int targetPage = index / pageSize;
        return new RedirectView("/posts?page=" + targetPage + "#post-" + postId);
    }

    @PostMapping("/myprofile/bio")
    public RedirectView updateBio(@RequestParam("bio") String bio,
                                  @AuthenticationPrincipal DefaultOidcUser principal) {
        String username = (String) principal.getAttributes().get("email");
        User user = userRepository.findUserByUsername(username).orElseThrow();
        user.setBio(bio);
        userRepository.save(user);

        return new RedirectView("/myprofile");
    }


}

