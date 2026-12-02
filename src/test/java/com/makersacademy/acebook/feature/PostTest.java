package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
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

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

// RANDOM_PORT starts the app on a free port for these tests, so you don't need to run it yourself
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PostTest {
    @LocalServerPort
    int port;

    @Autowired
    public UserRepository userRepository;

    @Autowired
    public PostRepository postRepository;

    @Autowired
    public CommentRepository commentRepository;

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
        testPost.setContent("This is a test post");
        postRepository.save(testPost);
    }

    //This block will run after each test
    @AfterEach
    public void tearDown() {
        //Clean up the test data after each test
        postRepository.deleteAll();
        userRepository.deleteAll();
        commentRepository.deleteAll();

        /*This will close the browser used for the test.
        * CHALLENGE: What do you think would happen if you omit this line?
        * By default Playwright runs the browser without showing a window - can you find a way to watch it while a test runs?
        * Can you think of a scenario where that might work in your favour/show you something useful?*/
        browserHelper.close();
    }

    @Test
    public void testIndexPageShowsAllPosts() {
        browserHelper.visit("/posts");

        /* Sometimes the next page takes a little bit of time to load -
        /* Playwright's assertThat keeps checking for a few seconds before it decides a test has failed. */
        assertThat(page.locator("#post-content-" + testPost.getId())).hasText(testPost.getContent());
    }

    @Test
    public void testUserCanCreateNewPost() {
        String newPostContent = faker.lorem().sentence();
        browserHelper.visit("/posts");

        page.locator("#new-post-content").fill(newPostContent);
        page.locator("#submit-new-post").click();

        long newPostId = testPost.getId() + 1;
        assertThat(page.locator("#post-content-" + newPostId)).hasText(newPostContent);
    }

    @Test
    public void testCannotPostIfLoggedInUserDoesNotExist() {
        browserHelper.visit("/posts");

        userRepository.delete(testUser);

        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();

        assertThat(page.locator("#error-message")).hasText("Operation failed - try again later");
    }

    @Test
    public void testUserCanNavigateToANewPage(){
        browserHelper.visit("/posts");
        page.locator("#new-post-content").fill("This is a new test post and should appear on another page");
        page.locator("#submit-new-post").click();
//        for (int i = 0; i < 13; i++) {
//            page.locator("#new-post-content").fill("This is a new test post");
//            page.locator("button:has-text('Submit')").click();
//        }
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();
        page.locator(".page-button").first().click();

        assertThat(page.getByText("This is a new test post and should appear on another page")).isVisible();

    }

    @Test
    public void testCanAddMultiplePosts() {
        browserHelper.visit("/posts");

//        create first post
        page.locator("#new-post-content").fill("First test post");
        page.locator("#submit-new-post").click();

//        create second post
        page.locator("#new-post-content").fill("Second test post");
        page.locator("#submit-new-post").click();

//        Verify both posts are visible on page
        assertThat(page.locator("body")).containsText("First test post");
        assertThat(page.locator("body")).containsText("Second test post");
    }
    @Test // test a user can comment on a post
    public void testUserCanCommentOnAPost() {
        browserHelper.visit("/posts");

        String commentText = "Great Post!";
        page.locator("#comment-input-" + testPost.getId()).fill(commentText);
        page.locator("#submit-comment-" + testPost.getId()).click();

        assertThat(page.locator("#comments-post-" + testPost.getId())).containsText(commentText);

        page.reload();
        assertThat(page.locator("#comments-post-" + testPost.getId())).containsText(commentText);
    }

    @Test
    public void testPostDisplaysAuthorNameAndAvatar() {
        browserHelper.visit("/posts");

        Locator postItem = page.locator("#post-" + testPost.getId());
        assertThat(postItem).containsText(testUser.getUsername());
        assertThat(postItem.locator("img")).hasAttribute("src", "/images/default-avatar.png");
    }

    @Test
    public void signedInUserCanSeeLogoutButton() {
        browserHelper.visit("/posts");
        // Verify post page has a log-out button //
        assertThat(page.locator("#logout-button")).hasText("Log out");
    }


    @Test
    public void testFlashMessageAppearsAndDisappears() {
        browserHelper.visit("/users/after-login");

        Locator flashMessage = page.locator("#flash-message");
        assertThat(flashMessage).isVisible();
        assertThat(flashMessage).containsText("Hello, you are logged in as " + testUser.getUsername());

        assertThat(flashMessage).isHidden();
    }

    @Test
    public void testFlashMessageOnlyShowsOnceAfterLogin() {
        browserHelper.visit("/users/after-login");
        assertThat(page.locator("#flash-message")).isVisible();

        // any later page load (e.g. after liking or commenting) should not show it again
        browserHelper.visit("/posts");
        assertThat(page.locator("#flash-message")).hasCount(0);
    }
}
