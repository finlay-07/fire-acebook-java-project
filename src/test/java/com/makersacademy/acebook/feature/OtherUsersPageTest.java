package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
import com.makersacademy.acebook.repository.LikesRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import net.datafaker.Faker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.servlet.view.RedirectView;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// RANDOM_PORT starts the app on a free port for these tests, so you don't need to run it yourself
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class OtherUsersPageTest {
    @LocalServerPort
    int port;

    @Autowired
    public UserRepository userRepository;

    @Autowired
    public PostRepository postRepository;

    @Autowired
    public CommentRepository commentRepository;

    @Autowired
    public LikesRepository likesRepository;

    BrowserHelper browserHelper;
    Page page;
    Faker faker;
    Post testPost;
    User testUser;

    //This block will run before each test and allows you to set-up your test data
    /* CHALLENGE: keep expanding/adapting this block to meet the needs of your tests
    /   - when you create your own test suites, work with some new BeforeEach/AfterEach flows as well
        - you can also investigate BeforeAll and AfterAll blocks as well for other types of operations and testing set-ups */
    @BeforeEach
    public void setup() {

        likesRepository.deleteAll();
        commentRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();

        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();
        faker = new Faker();

        //Saving a test user that we will use throughout the tests
        //The test user is always signed in (see TestSecurityConfiguration), so their email must match
        testUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        userRepository.save(testUser);

        //Creating a post linked to this test user
        testPost = new Post();
        testPost.setUser(testUser);
        testPost.setTitle("Title");
        testPost.setContent("This is a test post");
        postRepository.save(testPost);
    }

    //This block will run after each test
    @AfterEach
    public void tearDown() {
        //Clean up the test data after each test
        likesRepository.deleteAll();
        commentRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();

        /*This will close the browser used for the test.
         * CHALLENGE: What do you think would happen if you omit this line?
         * By default Playwright runs the browser without showing a window - can you find a way to watch it while a test runs?
         * Can you think of a scenario where that might work in your favour/show you something useful?*/
        browserHelper.close();
    }

    @Test
    public void testClickingOwnUsernameRedirectsToMyProfile() {
        browserHelper.visit("/posts");

        // Click your own username on testPost
        page.locator(".post-username").first().click();

        // Should redirect to /myprofile
        assertThat(page).hasURL(java.util.regex.Pattern.compile(".*/myprofile$"));
    }

    @Test
    public void testClickingOtherUsersUsernameShowsTheirProfile() {
        User otherUser = new User("other-user@example.com");
        userRepository.save(otherUser);

        Post otherPost = new Post();
        otherPost.setUser(otherUser);
        otherPost.setTitle("Other User Title");
        otherPost.setContent("Post from another user");
        postRepository.save(otherPost);

        browserHelper.visit("/posts");

        // Click the other user's username
        page.locator(".post-username", new Page.LocatorOptions().setHasText("other-user@example.com")).click();

        // Should navigate to /{otherUser.getId()}/profile and show their username and post
        assertThat(page).hasURL(java.util.regex.Pattern.compile(".*/" + otherUser.getId() + "/profile$"));
        assertThat(page.locator("body")).containsText("other-user@example.com");
        assertThat(page.locator("body")).containsText("Post from another user");
    }
}
