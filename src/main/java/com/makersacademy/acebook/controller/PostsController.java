package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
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
import org.springframework.web.servlet.view.RedirectView;
import com.makersacademy.acebook.model.Likes;
import com.makersacademy.acebook.repository.LikesRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import java.util.HashMap;
import java.util.List;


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

//    @GetMapping("/posts")
//    public String index(Model model) {
//        Iterable<Post> posts = postRepository.findAllByOrderByIdDesc();
//
//        model.addAttribute("posts", posts);
//        model.addAttribute("post", new Post());
//        return "posts/index";
//    }



    @GetMapping("/posts")
    public String index(Model model,
                        @AuthenticationPrincipal OAuth2User principal,
                        @RequestParam(defaultValue = "0") int page) {

        // Retrieve all posts
        // Iterable<Post> posts = postRepository.findAllByOrderByIdDesc();
        int pageNumber = Math.max(0, page);
        Page<Post> postsPage = postRepository.findAll(PageRequest.of(pageNumber, 10, Sort.by(Sort.Direction.DESC, "id")));
        List<Post> posts = postsPage.getContent();


        // Retrieve the currently logged-in user
        String email = principal.getAttribute("email");

        User currentUser = userRepository
                .findUserByUsername(email)
                .orElseThrow();

        // Retrieve the user's likes
        List<Likes> userLikes =
                likesRepository.findByUserId(currentUser.getId());

        // Count the likes for each post
        HashMap<Long, Long> likeCounts = new HashMap<>();

        for (Post post : posts) {
            Long count = likesRepository.countByPostId(post.getId());
            likeCounts.put(post.getId(), count);
        }

        // Send all the information to the HTML template
        model.addAttribute("post", new Post());
        model.addAttribute("userLikes", userLikes);
        model.addAttribute("likeCounts", likeCounts);
        model.addAttribute("posts", posts); //getting posts
        model.addAttribute("currentPage", pageNumber); //getting the current page
        model.addAttribute("totalPages", postsPage.getTotalPages()); //getting the total number of pages
        model.addAttribute("hasNext", postsPage.hasNext()); //bool whether there is a page after
        model.addAttribute("hasPrevious", postsPage.hasPrevious()); //bool whether there is a page before

        return "posts/index";
    }


    @PostMapping("/posts")
    public RedirectView create(@ModelAttribute Post post) {
        /*CHALLENGE: Do you notice anything about this bit of code? Is it already in use someplace else?
        Could you maybe think of a way to make retrieving principal information easier throughout your app?*/
        DefaultOidcUser principal = (DefaultOidcUser) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String userEmail = (String) principal.getAttributes().get("email");
        String userName = (String) principal.getAttributes().get("name");

        /*CHALLENGE: Try and understand what happens if an error occurs here.
        * What template gets brought up?
        * What mechanism tells Springboot to load that template?
        * How can you use it to your advantage on your own routes to handle errors in a user-friendly-way?*/
            User loggedInUser = userRepository
                    .findUserByUsername(userEmail)
                    .orElseThrow(() -> new IllegalStateException(
                            "Operation failed - try again later"
                    ));

        System.out.println(loggedInUser);
            post.setUser(loggedInUser);

            postRepository.save(post);
            return new RedirectView("/posts");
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
        }
        // redirects back to GET /posts so the updated list renders smoothly
        return new RedirectView("/posts");
    }
}
