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
import static org.hamcrest.Matchers.hasValue;
import static org.junit.jupiter.api.Assertions.*;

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
    public void testIndexPageShowsAllPosts() {
        browserHelper.visit("/posts");

        /* Sometimes the next page takes a little bit of time to load -
        /* Playwright's assertThat keeps checking for a few seconds before it decides a test has failed. */
        assertThat(page.locator("#post-content-" + testPost.getId())).hasText(testPost.getContent());
    }

    @Test
    public void testUserCanCreateNewPost() {
        String newTitleContent = faker.lorem().sentence();
        String newPostContent = faker.lorem().sentence();
        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill(newTitleContent);
        page.locator("#new-post-content").fill(newPostContent);
        page.locator("#submit-new-post").click();

        long newPostId = testPost.getId() + 1;
        assertThat(page.locator("#post-content-" + newPostId)).hasText(newPostContent);
    }

    @Test
    public void testCannotPostIfLoggedInUserDoesNotExist() {
        browserHelper.visit("/posts_page");

        userRepository.delete(testUser);
        page.locator("#new-title-content").fill("This is a new title");
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();

        assertThat(page.locator("#error-message")).hasText("Operation failed - try again later");
    }

    @Test
    public void testUserCanNavigateToANewPage(){
        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("A new test title");
        page.locator("#new-post-content").fill("This is a new test post and should appear on another page");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("A new test title");
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("A new test title");
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("A new test title");
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("A new test title");
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("A new test title");
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("A new test title");
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("A new test title");
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("A new test title");
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("A new test title");
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("A new test title");
        page.locator("#new-post-content").fill("This is a new test post");
        page.locator("#submit-new-post").click();
        page.locator(".page-button").first().click();

        assertThat(page.getByText("This is a new test post and should appear on another page")).isVisible();

    }

    @Test
    public void testCanAddMultiplePostsWithoutImage() {
        browserHelper.visit("/posts_page");  //as the posts and create a posts are on different pages, use playwright to direct it to each specific correct page.

//        create first post
        page.locator("#new-title-content").fill("First test title");
        page.locator("#new-post-content").fill("First test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts");
        assertThat(page.locator("body")).containsText("First test title");
        assertThat(page.locator("body")).containsText("First test post");

//        create second post
        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("Second test title");
        page.locator("#new-post-content").fill("Second test post");
        page.locator("#submit-new-post").click();

//        Verify both posts are visible on page
        browserHelper.visit("/posts");
        assertThat(page.locator("body")).containsText("Second test title");
        assertThat(page.locator("body")).containsText("Second test post");
    }


    @Test //Test if a user can upload an image to their post
    public void testIfUserCanUploadImageToPost() {
        browserHelper.visit("/posts_page"); //visit the post page

        page.locator("#new-title-content").fill("This is a test title");
        page.locator("#new-photo").setInputFiles(Paths.get("src/test/resources/test-image.png.jpg"));
        page.locator("#new-post-content").fill("This is my test content");
        page.locator("#submit-new-post").click();


        browserHelper.visit("/posts");

        assertThat(page.locator("body")).containsText("This is a test title");
        assertThat(page.locator(".post-photos")).isVisible();
        assertThat(page.locator("body")).containsText("This is my test content");


    }




    @Test
    public void testIfUserCanCreateAPostWithVideosAndImages() {

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("This is a test title");
        page.locator("#new-photo").setInputFiles(Paths.get("src/test/resources/test-image.png.jpg"));
        page.locator("#new-video").setInputFiles(Paths.get("src/test/resources/test-video.mp4"));
        page.locator("#new-post-content").fill("This is my test content");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts");


        assertThat(page.locator("body")).containsText("This is a test title");
        assertThat(page.locator(".post-photos").nth(0)).isVisible();
        page.locator(".next-button").nth(0).click();
        assertThat(page.locator(".video-display").nth(0)).isVisible();

        assertThat(page.locator("body")).containsText("This is my test content");



    }




    @Test
    public void testIfUserCanCreateMultiplePostWithVideosAndImages() {

        // Create the first post
        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("This is a test title");
        page.locator("#new-photo").setInputFiles(Paths.get("src/test/resources/test-image.png.jpg"));
        page.locator("#new-video").setInputFiles(Paths.get("src/test/resources/test-video.mp4"));
        page.locator("#new-post-content").fill("This is my test content");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts");

        // Check the first post
        assertThat(page.locator("body")).containsText("This is a test title");
        assertThat(page.locator("body")).containsText("This is my test content");
        assertThat(page.locator(".post-photos").nth(0)).isVisible();

        // Click the carousel button to display the video
        page.locator(".next-button").nth(0).click();
        assertThat(page.locator(".video-display").nth(0)).isVisible();


        // Create the second post
        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("This is a test title 2");
        page.locator("#new-photo").setInputFiles(Paths.get("src/test/resources/test-image.png.jpg"));
        page.locator("#new-video").setInputFiles(Paths.get("src/test/resources/test-video.mp4"));
        page.locator("#new-post-content").fill("This is my test content 2");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts");

        // Check the second post
        assertThat(page.locator("body")).containsText("This is a test title 2");
        assertThat(page.locator("body")).containsText("This is my test content 2");
        assertThat(page.locator(".post-photos").nth(0)).isVisible();

        // Click the newest post's carousel button
        page.locator(".next-button").nth(0).click();
        assertThat(page.locator(".video-display").nth(0)).isVisible();

        // Check the original post's carousel
        assertThat(page.locator(".post-photos").nth(1)).isVisible();

        page.locator(".next-button").nth(1).click();
        assertThat(page.locator(".video-display").nth(1)).isVisible();

        // Check that both images and videos exist
        assertThat(page.locator(".post-photos")).hasCount(2);
        assertThat(page.locator(".video-display")).hasCount(2);
    }


        @Test //test to see if users can upload multiple posts with photos
    public void testUsersCanUploadMultiplePostsWithPictures() {
        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("This is test title one");
            page.locator("#new-photo").setInputFiles(Paths.get("src/test/resources/test-image.png.jpg"));
        page.locator("#new-post-content").fill("This is my test content one");
        page.locator("#submit-new-post").click();



        browserHelper.visit("/posts");

        assertThat(page.locator("body")).containsText("This is test title one");
        assertThat(page.locator(".post-photos")).isVisible();
        assertThat(page.locator("body")).containsText("This is my test content one");


        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("This is test title two");
            page.locator("#new-photo").setInputFiles(Paths.get("src/test/resources/test-image.png.jpg"));
        page.locator("#new-post-content").fill("This is my test content two");
        page.locator("#submit-new-post").click();



        browserHelper.visit("/posts");

        assertThat(page.locator("body")).containsText("This is test title two");
        assertThat(page.locator(".post-photos").nth(1)).isVisible();
        assertThat(page.locator("body")).containsText("This is my test content two");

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
    public void testSignedInUserCanSeeLogoutButton() {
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

    @Test
    public void testEmptyTitleSubmissionDoesNotCreatePost() {
        long initialPostCount = postRepository.count();

        browserHelper.visit("/posts_page");
        page.fill("#new-title-content", "");
        page.fill("#new-post-content", "Body without a title");
        page.click("#submit-new-post");

        assertEquals(initialPostCount, postRepository.count());
    }

    @Test
    public void testLikingPostPreservesScrollPosition() {
        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("1");
        page.locator("#new-post-content").fill("First test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("2");
        page.locator("#new-post-content").fill("Second test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("3");
        page.locator("#new-post-content").fill("Third test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("4");
        page.locator("#new-post-content").fill("Fourth test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("5");
        page.locator("#new-post-content").fill("Fifth test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("6");
        page.locator("#new-post-content").fill("Sixth test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("7");
        page.locator("#new-post-content").fill("Seventh test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("8");
        page.locator("#new-post-content").fill("Eight test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts");
        Locator secondPost = page.locator("li.post-main.post-item", new Page.LocatorOptions().setHasText("Second test post"));
        secondPost.locator("form:not(.delete-form) button").first().click();
        assertThat(secondPost).isInViewport();
    }

    @Test
    public void testCommentsPostPreservesScrollPosition() {
        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("1");
        page.locator("#new-post-content").fill("First test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("2");
        page.locator("#new-post-content").fill("Second test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("3");
        page.locator("#new-post-content").fill("Third test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("4");
        page.locator("#new-post-content").fill("Fourth test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("5");
        page.locator("#new-post-content").fill("Fifth test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("6");
        page.locator("#new-post-content").fill("Sixth test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("7");
        page.locator("#new-post-content").fill("Seventh test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts_page");
        page.locator("#new-title-content").fill("8");
        page.locator("#new-post-content").fill("Eight test post");
        page.locator("#submit-new-post").click();

        browserHelper.visit("/posts");
        Locator secondPost = page.locator("li.post-item", new Page.LocatorOptions().setHasText("Second test post"));
        String commentText = "Great Post!";

        secondPost.locator("input[id^='comment-input-']").fill(commentText);
        secondPost.locator("button[id^='submit-comment-']").click();


        assertThat(secondPost).isInViewport();
        assertThat(secondPost).containsText(commentText);

        page.reload();
        assertThat(secondPost).containsText(commentText);
    }

    // comments are sorted by date/time posted
    @Test
    public void testCommentsAreShownOldestFirst() {
        Post post = new Post();
        post.setUser(testUser);
        post.setTitle("Sorting test");
        post.setContent("Checking comment order");
        postRepository.save(post);

        commentRepository.save(new Comment("First comment", post, testUser));
        commentRepository.save(new Comment("Second comment", post, testUser));
        commentRepository.save(new Comment("Third comment", post, testUser));

        browserHelper.visit("/posts");

        Locator comments = page.locator("#comments-post-" + post.getId() + " .comment-text");
        assertThat(comments).hasText(new String[] {
                "First comment",
                "Second comment",
                "Third comment"
        });
    }

    @Test
    public void testThreeDotMenuShowsForOwner() {
        browserHelper.visit("/posts");

        // Your own post from @BeforeEach should show the 3-dot menu
        assertThat(page.locator("details.post-menu")).isVisible();
    }

    @Test
    public void testEditPostUpdatesText() {
        browserHelper.visit("/posts");

        // Before editing, "Edited:" should not appear on the post
        assertThat(page.locator("#post-" + testPost.getId())).not().containsText("Edited:");

        // Open 3-dot menu and click Edit
        page.locator("summary.post-menu-btn").first().click();
        page.locator("a:has-text('Edit')").first().click();

        // Change title and content, then submit
        page.locator("#new-title-content").fill("Edited Title");
        page.locator("#new-post-content").fill("Edited Content");
        page.locator("#submit-new-post").click();

        // Check updated text AND "Edited:" timestamp appear on /posts
        assertThat(page.locator("body")).containsText("Edited Title");
        assertThat(page.locator("body")).containsText("Edited Content");
        assertThat(page.locator("#post-" + testPost.getId())).containsText("Edited: Just now");
    }

    @Test
    public void testEditedTimestampShowsMinutesAgo() {
        testPost.setUpdatedAt(java.time.LocalDateTime.now().minusMinutes(15));
        postRepository.save(testPost);

        browserHelper.visit("/posts");

        assertThat(page.locator("#post-" + testPost.getId())).containsText("Edited: 15m");
    }



    // Testing the ability to share a post
    @Test
    public void testAbleToSharePost() {
        browserHelper.visit("/posts");
        Locator shareButton = page.locator(".share-button").first();
        assertThat(shareButton).isVisible();
        assertThat(shareButton).isEnabled();
        shareButton.click();
    }


    @Test
    public void testDeletePostRemovesIt() {
        browserHelper.visit("/posts");

        // Click OK on the "Are you sure?" pop-up
        page.onDialog(dialog -> dialog.accept());

        // Open 3-dot menu and click Delete
        page.locator("summary.post-menu-btn").click();
        page.locator("button.delete-button").click();

        // Check the old post title is gone from /posts
        assertThat(page.locator("body")).not().containsText(testPost.getTitle());
    }


    @Test

    public void testDraftIsSavedInDataBaseAsTrue() {
        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("test title");
        page.locator("#new-post-content").fill("test content");
        page.locator("#save-post-draft").click();

            Post savedPost = postRepository.findByTitle("test title").orElseThrow();

            assertTrue(savedPost.isDraft());


    }


    @Test

    public void testIfPostIsSavedAsFalseWhenNotADraft() {
        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("hello");
        page.locator("#new-post-content").fill("bye");
        page.locator("#submit-new-post").click();


        Post savedPost = postRepository.findByTitle("hello").orElseThrow();

        assertFalse(savedPost.isDraft());


    }


    @Test
    public void testIfDraftPostIsInMyProfile() {

        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("hello");
        page.locator("#new-post-content").fill("bye");
        page.locator("[value='Save as Draft']").click();

        browserHelper.visit("/myprofile");
        page.getByText("Posts & Drafts", new Page.GetByTextOptions()
                .setExact(true)).click();

        page.locator("#my-drafts-summary").click();

        assertThat(page.locator("#my-drafts-list")).isVisible();

//        assertThat(page.locator("#my-drafts-list").getByText("hello"));

    }


    @Test
    public void testIfWhenUsersClickDraftPostItShowsTheirSavedText() {

        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("hello");
        page.locator("#new-post-content").fill("bye");
        page.locator("#save-post-draft").click();


        browserHelper.visit("/myprofile");
        page.getByText("Posts & Drafts", new Page.GetByTextOptions()
                .setExact(true)).click();

        page.locator("#my-drafts-summary").click();



        page.locator("#my-drafts-list").getByText("hello",
                new Locator.GetByTextOptions().setExact(true)).click();

        assertThat(page.locator("#new-title-content")).hasValue("hello");
        assertThat(page.locator("#new-post-content")).hasValue("bye");
 //we use hasValue instead of containsText as we are checking values inside the form inputs rather than the text on the webpage


    }

    @Test
    public void testIfUsersCanPostTheirDraftsAndAppearsOnMainPage() {

        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("hello");
        page.locator("#new-post-content").fill("bye");
        page.locator("#save-post-draft").click();

        browserHelper.visit("/myprofile");
        page.getByText("Posts & Drafts", new Page.GetByTextOptions()
                .setExact(true)).click();

        page.locator("#my-drafts-summary").click();

        assertThat(page.locator("#my-drafts-list")).isVisible();

        page.locator("#my-drafts-list").getByText("hello").click();

        assertThat(page.locator("#new-title-content")).hasValue("hello");
        assertThat(page.locator("#new-post-content")).hasValue("bye");//we use hasValue instead of containsText as we are checking values inside the form inputs rather than the text on the webpage
        page.locator("#submit-new-post").click();


        browserHelper.visit("/posts");

        assertThat(page.locator("body")).containsText("hello");


    }



    @Test
    public void testIfUsersCanSaveDraftPostAsADraftsAgainAndNoDuplicateIsCreated() {

        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("hello");
        page.locator("#new-post-content").fill("bye");
        page.locator("#save-post-draft").click();

        browserHelper.visit("/myprofile");

        page.getByText("Posts & Drafts", new Page.GetByTextOptions()
                .setExact(true)).click();

        page.locator("#my-drafts-summary").click();

        assertThat(page.locator("#my-drafts-list")).isVisible();

        page.locator("#my-drafts-list").getByText("hello").click();

        assertThat(page.locator("#new-title-content")).hasValue("hello");
        assertThat(page.locator("#new-post-content")).hasValue("bye");

        page.locator("#save-post-draft").click();

        browserHelper.visit("/myprofile");

        page.getByText("Posts & Drafts", new Page.GetByTextOptions()
                .setExact(true)).click();

        page.locator("#my-drafts-summary").click();

        assertThat(page.locator("#my-drafts-list li")).hasCount(1);
    }
}
