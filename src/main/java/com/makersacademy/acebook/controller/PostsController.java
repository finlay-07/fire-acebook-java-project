package com.makersacademy.acebook.controller;
import java.nio.file.*;
import java.time.LocalDateTime;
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
public class PostsController {

    @Autowired
    PostRepository postRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    CommentRepository commentRepository;
    @Autowired
    LikesRepository likesRepository;
    @Autowired
    SavesRepository savesRepository;
    @Autowired
    CommentLikesRepository commentLikesRepository;
    @Autowired
    NotificationRepository notificationRepository;
    @Autowired
     StoryRepository storyRepository;
    @Autowired
    FriendshipRepository friendshipRepository;

    @GetMapping("/posts")
    public String index(Model model,
                        @AuthenticationPrincipal OAuth2User principal,
                        @RequestParam(defaultValue = "0") int page) {

        // Retrieve all posts - this is for the page numbers
        int pageNumber = Math.max(0, page);
        Page<Post> postsPage = postRepository.findAllByDraftFalse(PageRequest.of(pageNumber, 10, Sort.by(Sort.Direction.DESC, "id")));
        List<Post> posts = postsPage.getContent();

        // Retrieve the currently logged-in user
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();

        // Retrieve the user's likes
        List<Likes> userLikes =
                likesRepository.findByUserId(currentUser.getId());

        // Retrieve the user's saves
        List<Save> userSaves = savesRepository.findByUserId(currentUser.getId());

        // Count the likes for each post
        HashMap<Long, Long> likeCounts = new HashMap<>();

        // Counts post and adds to HashMap
        for (Post post : posts) {
            Long count = likesRepository.countByPostId(post.getId());
            likeCounts.put(post.getId(), count);
        }

        // which reaction the current user gave each comment (commentId -> reaction)
        Map<Long, Reaction> myReactions = new HashMap<>();
        for (CommentLike commentLike : commentLikesRepository.findByUserId(currentUser.getId())) {
            myReactions.put(commentLike.getCommentId(), commentLike.getReaction());
        }

        // how many of each reaction every comment on this page has (commentId -> {reaction -> count})
        Map<Long, Map<Reaction, Long>> reactionCounts = new HashMap<>();
        for (Post post : posts) {
            for (Comment comment : post.getComments()) {
                Map<Reaction, Long> counts = new EnumMap<>(Reaction.class);   // keeps the same order as the enum
                for (CommentLike commentLike : commentLikesRepository.findByCommentId(comment.getId())) {
                    counts.merge(commentLike.getReaction(), 1L, Long::sum);   // add 1 to that reaction's count
                }
                reactionCounts.put(comment.getId(), counts);
            }
        }

        //list of all friends who have accepted friendship request
        List<User> allowedUsers = new ArrayList<>();
        allowedUsers.add(currentUser);
        allowedUsers.addAll(friendshipRepository.findAcceptedFriends(currentUser));
        allowedUsers.addAll(friendshipRepository.findAcceptedFriendsFromRequests(currentUser));

        List<Story> activeStories = storyRepository.findByUserInAndExpiresAtAfterOrderByCreatedAtAsc(allowedUsers, LocalDateTime.now());

        // Group active stories by user so each person appears once in the top carousel
        Map<User, List<Story>> storiesByUser = new LinkedHashMap<>();
        for (Story story : activeStories) {
            storiesByUser.computeIfAbsent(story.getUser(), k -> new ArrayList<>()).add(story);
        }

        model.addAttribute("storiesByUser", storiesByUser);

        // Send all the information to the HTML template
        model.addAttribute("posts", posts);
        model.addAttribute("post", new Post());
        model.addAttribute("userLikes", userLikes);
        model.addAttribute("likeCounts", likeCounts);
        model.addAttribute("currentPage", pageNumber); //getting the current page
        model.addAttribute("totalPages", postsPage.getTotalPages()); //getting the total number of pages
        model.addAttribute("hasNext", postsPage.hasNext()); //bool whether there is a page after
        model.addAttribute("hasPrevious", postsPage.hasPrevious()); //bool whether there is a page before
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("userSaves", userSaves);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("myReactions", myReactions); // replaces likedCommentIds
        model.addAttribute("reactionCounts", reactionCounts); // replaces commentLikeCounts
        model.addAttribute("reactions", Reaction.values()); // the 9 emoji buttons, in order


        return "posts/index";
    }

    @GetMapping("/drafts")
    public String draftsPage(Model model, @AuthenticationPrincipal OAuth2User principal, @RequestParam(defaultValue = "0") int page) {

        String email = principal.getAttribute("email");
        //find current user logged in
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();

        int pageNumber = Math.max(0, page);
        Page<Post> draftsPage = postRepository.findByUserAndDraftTrue(currentUser, PageRequest.of(pageNumber, 10, Sort.by(Sort.Direction.DESC, "id")));

        model.addAttribute("drafts", draftsPage);

        return "posts/drafts";
    }


    @PostMapping("/posts_page")
    public RedirectView create(@ModelAttribute Post post,
                               @RequestParam(value = "photoFile", required = false) MultipartFile[] photoFiles,
                               @RequestParam(value = "videoFile", required = false) MultipartFile[] videoFiles,
                               @RequestParam(value = "action", required = false) String draftPost,
                               RedirectAttributes redirectAttributes) throws IOException {

        // Not a clue what this does but looks important
        DefaultOidcUser principal = (DefaultOidcUser) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        // Getting the current user
        String userEmail = (String) principal.getAttributes().get("email");
        User loggedInUser = userRepository.findUserByUsername(userEmail)
                .orElseThrow(() -> new IllegalStateException(
                        "Operation failed - try again later"
                ));
        post.setUser(loggedInUser);

        // To do with photos

        List<String> photoPaths = new ArrayList<>();
        post.setPhotos(null);
        if (photoFiles != null) {

            for (MultipartFile photoFile : photoFiles) {
                if (!photoFile.isEmpty()) {
                    redirectAttributes.addFlashAttribute("photoUploaded", true);

                    Files.createDirectories(Paths.get("uploads"));

                    String filename = UUID.randomUUID() + "_" +
                            Paths.get(photoFile.getOriginalFilename()).getFileName();

                    Path filePath = Paths.get("uploads", filename);

                    Files.copy(photoFile.getInputStream(), filePath,
                            StandardCopyOption.REPLACE_EXISTING);

                    photoPaths.add("/uploads/" + filename);
                }
            }

        }
        post.setPhotos(photoPaths.toArray(new String[0]));

        List<String> videoPaths = new ArrayList<>();
        post.setVideos(null);
        if (videoFiles != null) {

            for (MultipartFile videoFile : videoFiles) {

                if (!videoFile.isEmpty()) {
                    redirectAttributes.addFlashAttribute("videoUploaded", true);

                    Files.createDirectories(Paths.get("uploads"));

                    String filename = UUID.randomUUID() + "_" +
                            Paths.get(videoFile.getOriginalFilename()).getFileName();

                    Path filePath = Paths.get("uploads", filename);

                    Files.copy(videoFile.getInputStream(), filePath,
                            StandardCopyOption.REPLACE_EXISTING);

                    videoPaths.add("/uploads/" + filename);
                }
            }
        }
        post.setVideos(videoPaths.toArray(new String[0]));


        if ("Save as Draft".equals(draftPost)) {

            post.setDraft(true);

        } else {
            post.setDraft(false);
        }

        // saving post into the database
        postRepository.save(post);

        return new RedirectView("/posts");
    }

    @GetMapping("/posts/{postID}")
    public ModelAndView sharePost(Model model, @PathVariable("postID") Long postID, @AuthenticationPrincipal OAuth2User principal){
        String email = principal.getAttribute("email");
        //find current user logged in
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        Post post = postRepository.findById(postID).orElseThrow();

        ModelAndView mav = new ModelAndView("posts/sharePosts");
        mav.addObject("post", post);
        mav.addObject("currentUser", currentUser);
        mav.addObject("likeCounts", Map.of(post.getId(), likesRepository.countByPostId(post.getId())));
        mav.addObject("userLikes", likesRepository.findByUserId(currentUser.getId()));
        mav.addObject("userSaves", savesRepository.findByUserId(currentUser.getId()));
        return mav;
    }


    // Handles form submissions sent to /posts/{id}/comments for a specific post
    @PostMapping("/posts/{postId}/comments")
    public RedirectView createComment(
            @PathVariable Long postId,  // reads {postId} from url path
            @RequestParam String content // reads the 'content' input field from the submitted html form
    ) {
        // finds the target post or throws an exception if no post exists with that id
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid post id: " + postId));

        // reads the currently signed in users email the same way create does
        DefaultOidcUser principal = (DefaultOidcUser) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String userEmail = (String) principal.getAttributes().get("email");
        //loads the matching User row from the users table
        User loggedInUser = userRepository
                .findUserByUsername(userEmail)
                .orElseThrow(() -> new IllegalStateException(
                        "Operation failed - try again later"
                ));
        //only saves non-blank comments, and cuts excess whitespace
        if (content != null && !content.isBlank()) {
            Comment comment = new Comment(content.trim(), post, loggedInUser);
            commentRepository.save(comment);
            //notification
            Long creatorId = post.getUser().getId(); // this is getting the creator id
            if (!Objects.equals(creatorId, loggedInUser.getId())) {
                Notification notification = new Notification();
                notification.setCauserId(loggedInUser.getId()); // the user who caused the notification
                notification.setPostId(post.getId()); // making sure the id matches the id of the post
                notification.setRecipientId(creatorId); //the person who owns the post
                notification.setType("comment"); // this is a like method
                notification.setRead(false); // setting is read to false because user wont have red yet
                notificationRepository.save(notification);
            }
        }
        // redirects back to GET /posts so the updated list renders smoothly
        return new RedirectView("/posts");
    }


    @GetMapping("/posts_page")
    public String posts_page(Model model,
                             @AuthenticationPrincipal OAuth2User principal) {
        model.addAttribute("post", new Post());
        return "posts/posts_page";
    }

    @PostMapping("/posts/delete")
    public String deletePost(@RequestParam Long postId, @AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        Post post = postRepository.findById(postId).orElseThrow();
        if (currentUser.getId() != null && currentUser.getId().equals(post.getUser().getId())) {
            postRepository.deleteById(postId);
        }
        return "redirect:/posts";
    }


    @GetMapping("drafts/{id}/edit")
    public String editDraft(@PathVariable Long id,
                            Model model,
                            @AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");

        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        Post draft = postRepository.findById(id).orElseThrow();


        if (currentUser.getId().equals(draft.getUser().getId()) && draft.isDraft()) {

            model.addAttribute("post", draft);

            return "posts/drafts";


        }

        return "redirect:/myprofile";

    }


    @GetMapping("/posts/{postId}/edit")
    public String showEditPost(@PathVariable Long postId,
                               @AuthenticationPrincipal OAuth2User principal, Model model) {
        String email = principal.getAttribute("email");

        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        Post post = postRepository.findById(postId).orElseThrow();

        if (currentUser.getId() != null & currentUser.getId().equals(post.getUser().getId())) {
            model.addAttribute("post", post);
            return "posts/editPosts";
        }
        return "redirect:/posts";
    }

    // Step 2: Save the edited title and content
    @PostMapping("/posts/{postId}/edit")
    public String editPost(@PathVariable Long postId,
                           @RequestParam String title,
                           @RequestParam String content,
                           @RequestParam(value = "photoFile", required = false)
                           MultipartFile[] photoFiles,
                           @RequestParam(value = "videoFile", required = false) MultipartFile[] videoFiles,
                           @AuthenticationPrincipal OAuth2User principal, RedirectAttributes redirectAttributes,
                           @RequestParam(value = "removeImage", required = false) String[] removeImage,
                           @RequestParam(value = "removeVideo", required = false) String[] removeVideo) throws IOException {
        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        Post post = postRepository.findById(postId).orElseThrow();

        if (currentUser.getId() != null && currentUser.getId().equals(post.getUser().getId())) {
            post.setTitle(title);
            post.setContent(content);
            // Retrieve existing photos and videos
            List<String> photoPaths = new ArrayList<>();
            List<String> videoPaths = new ArrayList<>();

            if (post.getPhotos() != null) {
                photoPaths.addAll(Arrays.asList(post.getPhotos()));
            }

            if (post.getVideos() != null) {
                videoPaths.addAll(Arrays.asList(post.getVideos()));
            }

            // Remove selected photos
            if (removeImage != null) {
                photoPaths.removeAll(Arrays.asList(removeImage));
            }
// Add new photos
            if (photoFiles != null) {
                for (MultipartFile photoFile : photoFiles) {
                    if (!photoFile.isEmpty()) {

                        redirectAttributes.addFlashAttribute("photoUploaded", true);

                        Files.createDirectories(Paths.get("uploads"));

                        String filename = UUID.randomUUID() + "_" +
                                Paths.get(photoFile.getOriginalFilename()).getFileName();

                        Path filePath = Paths.get("uploads", filename);

                        Files.copy(photoFile.getInputStream(), filePath,
                                StandardCopyOption.REPLACE_EXISTING);

                        photoPaths.add("/uploads/" + filename);
                    }
                }
            }

// Remove existing videos
            if (removeVideo != null) {
                videoPaths.removeAll(Arrays.asList(removeVideo));
            }

// Add new videos
            if (videoFiles != null) {
                for (MultipartFile videoFile : videoFiles) {
                    if (!videoFile.isEmpty()) {

                        redirectAttributes.addFlashAttribute("videoUploaded", true);

                        Files.createDirectories(Paths.get("uploads"));

                        String filename = UUID.randomUUID() + "_" +
                                Paths.get(videoFile.getOriginalFilename()).getFileName();

                        Path filePath = Paths.get("uploads", filename);

                        Files.copy(videoFile.getInputStream(), filePath,
                                StandardCopyOption.REPLACE_EXISTING);

                        videoPaths.add("/uploads/" + filename);
                    }
                }
            }

            post.setPhotos(photoPaths.toArray(new String[0]));
            post.setVideos(videoPaths.toArray(new String[0]));
            post.setUpdatedAt(LocalDateTime.now());
            postRepository.save(post);
        }

        return "redirect:/posts";
    }


    @PostMapping("/drafts/{id}/edit")
    public String postDraft(
            @PathVariable Long id,
            @RequestParam(value = "action", required = false) String draftPost,
            @RequestParam(value = "photoFile", required = false) MultipartFile[] photoFiles,
            @RequestParam(value = "videoFile", required = false) MultipartFile[] videoFiles,
            @RequestParam(value = "removeImage", required = false) String[] removeImage,
            @RequestParam(value = "removeVideo", required = false) String[] removeVideo,
            RedirectAttributes redirectAttributes,
            Post post,
            @AuthenticationPrincipal OAuth2User principal) throws IOException {

        String email = principal.getAttribute("email");
        User currentUser = userRepository.findUserByUsername(email).orElseThrow();
        Post draft = postRepository.findById(id).orElseThrow();

        if (currentUser.getId().equals(draft.getUser().getId()) && draft.isDraft()) {

            draft.setTitle(post.getTitle());
            draft.setContent(post.getContent());

            // Create lists to store photos and videos
            List<String> photoPaths = new ArrayList<>();
            List<String> videoPaths = new ArrayList<>();

            // Keep existing photos
            if (draft.getPhotos() != null) {
                photoPaths.addAll(Arrays.asList(draft.getPhotos()));
            }

            // Keep existing videos
            if (draft.getVideos() != null) {
                videoPaths.addAll(Arrays.asList(draft.getVideos()));
            }

            // Remove existing photos if requested
            if (removeImage != null) {
                photoPaths.removeAll(Arrays.asList(removeImage));
            }

            // Upload additional photos
            if (photoFiles != null) {

                for (MultipartFile photoFile : photoFiles) {

                    if (!photoFile.isEmpty()) {

                        redirectAttributes.addFlashAttribute("photoUploaded", true);

                        Files.createDirectories(Paths.get("uploads"));

                        String filename = UUID.randomUUID() + "_" +
                                Paths.get(photoFile.getOriginalFilename()).getFileName();

                        Path filePath = Paths.get("uploads", filename);

                        Files.copy(photoFile.getInputStream(), filePath,
                                StandardCopyOption.REPLACE_EXISTING);

                        photoPaths.add("/uploads/" + filename);
                    }
                }
            }

            // Remove existing videos if requested
            if (removeVideo !=null) {
                videoPaths.removeAll(Arrays.asList(removeVideo));
            }

            // Upload additional videos
            if (videoFiles != null) {

                for (MultipartFile videoFile : videoFiles) {

                    if (!videoFile.isEmpty()) {

                        redirectAttributes.addFlashAttribute("videoUploaded", true);

                        Files.createDirectories(Paths.get("uploads"));

                        String filename = UUID.randomUUID() + "_" +
                                Paths.get(videoFile.getOriginalFilename()).getFileName();

                        Path filePath = Paths.get("uploads", filename);

                        Files.copy(videoFile.getInputStream(), filePath,
                                StandardCopyOption.REPLACE_EXISTING);

                        videoPaths.add("/uploads/" + filename);
                    }
                }
            }

            // Convert lists into arrays and update the draft
            draft.setPhotos(photoPaths.toArray(new String[0]));
            draft.setVideos(videoPaths.toArray(new String[0]));

            // Save as draft or publish
            if ("Save as Draft".equals(draftPost)) {
                draft.setDraft(true);
            } else if ("Submit".equals(draftPost)) {
                draft.setDraft(false);
            }

            postRepository.save(draft);

            if (draft.isDraft()) {
                return "redirect:/myprofile";
            } else {
                return "redirect:/posts";
            }
        }

        return "redirect:/myprofile";
    }
}