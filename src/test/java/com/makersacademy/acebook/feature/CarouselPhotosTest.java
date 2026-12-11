package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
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

import java.nio.file.Path;
import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;


@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CarouselPhotosTest {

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
    public void testIfUsersCanNavigateToTheNextPhotoUsingArrows() {

        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("This is a test title");
        page.locator("#new-photo").setInputFiles(new Path[]{
                Paths.get("src/test/resources/test-image.png.jpg"),
                Paths.get("src/test/resources/test-image.png.jpg")});
        page.locator("#new-post-content").fill("This is my test content");
        page.locator("#submit-new-post").click();

        browserHelper.visit(("/posts"));

        System.out.println("Carousels: " + page.locator(".carousel").count());

        System.out.println("Slides: " + page.locator(".carousel-slide").count());

        System.out.println("Next buttons: " + page.locator(".next-button").count());

        Locator carousel = page.locator(".carousel").first();

        Locator firstPhoto = carousel.locator(".carousel-slide").nth(0);
        Locator secondPhoto = carousel.locator(".carousel-slide").nth(1);

        assertThat(firstPhoto).isVisible();
        assertThat(secondPhoto).isHidden();

        carousel.locator(".next-button").click();


        assertThat(secondPhoto).isVisible();
        assertThat(firstPhoto).isHidden();
    }

    @Test
    public void testIfUsersCanNavigateToThePreviousPhotoUsingArrows() {

        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("This is a test title");
        page.locator("#new-photo").setInputFiles(new Path[]{
                Paths.get("src/test/resources/test-image.png.jpg"),
                Paths.get("src/test/resources/test-image.png.jpg")});
        page.locator("#new-post-content").fill("This is my test content");
        page.locator("#submit-new-post").click();

        browserHelper.visit(("/posts"));

        Locator carousel = page.locator(".carousel").first();

        Locator firstPhoto = carousel.locator(".carousel-slide").nth(0);
        Locator secondPhoto = carousel.locator(".carousel-slide").nth(1);

        assertThat(firstPhoto).isVisible();
        assertThat(secondPhoto).isHidden();

        carousel.locator(".next-button").click();


        assertThat(secondPhoto).isVisible();
        assertThat(firstPhoto).isHidden();


        carousel.locator(".prev-button").click();
        assertThat(firstPhoto).isVisible();
        assertThat(secondPhoto).isHidden();

    }


    @Test
    public void testIfCarouselSupportsPhotosAndVideos() {

        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("This is a test title");
        page.locator("#new-photo").setInputFiles(new Path[]{
                Paths.get("src/test/resources/test-image.png.jpg"),
                Paths.get("src/test/resources/test-image.png.jpg")});

        page.locator("#new-video").setInputFiles(new Path[]{
                Paths.get("src/test/resources/test-video.mp4")});


        page.locator("#new-post-content").fill("This is my test content");
        page.locator("#submit-new-post").click();


        browserHelper.visit(("/posts"));

        Locator carousel = page.locator(".carousel").first();
        assertThat(carousel.locator(".prev-button")).isHidden();

        Locator firstPhoto = carousel.locator(".carousel-slide").nth(0);
        Locator secondPhoto = carousel.locator(".carousel-slide").nth(1);
        Locator firstVideo = carousel.locator(".carousel-slide").nth(2);

        assertThat(firstPhoto).isVisible();
        assertThat(secondPhoto).isHidden();
        assertThat(firstVideo).isHidden();


        carousel.locator(".next-button").click();

        assertThat(firstPhoto).isHidden();
        assertThat(secondPhoto).isVisible();
        assertThat(firstVideo).isHidden();


        carousel.locator(".next-button").click();

        assertThat(firstPhoto).isHidden();
        assertThat(secondPhoto).isHidden();
        assertThat(firstVideo).isVisible();

    }

    @Test
    public void testWhenNavigatingPrevButtonHiddenOnFirstPhoto() {

        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("This is a test title");
        page.locator("#new-photo").setInputFiles(new Path[]{
                Paths.get("src/test/resources/test-image.png.jpg"),
                Paths.get("src/test/resources/test-image.png.jpg")});

        page.locator("#new-video").setInputFiles(new Path[]{
                Paths.get("src/test/resources/test-video.mp4")});


        page.locator("#new-post-content").fill("This is my test content");
        page.locator("#submit-new-post").click();


        browserHelper.visit(("/posts"));
        Locator carousel = page.locator(".carousel").first();
        assertThat(carousel.locator(".prev-button")).isHidden();
    }

    @Test
    public void testWhenNavigatingNextButtonHiddenOnLastPhoto() {

        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("This is a test title");
        page.locator("#new-photo").setInputFiles(new Path[]{
                Paths.get("src/test/resources/test-image.png.jpg"),
                Paths.get("src/test/resources/test-image.png.jpg")});

        page.locator("#new-video").setInputFiles(new Path[]{
                Paths.get("src/test/resources/test-video.mp4")});


        page.locator("#new-post-content").fill("This is my test content");
        page.locator("#submit-new-post").click();


        browserHelper.visit(("/posts"));
        Locator carousel = page.locator(".carousel").first();


        Locator firstPhoto = carousel.locator(".carousel-slide").nth(0);
        Locator secondPhoto = carousel.locator(".carousel-slide").nth(1);
        Locator firstVideo = carousel.locator(".carousel-slide").nth(2);

        assertThat(firstPhoto).isVisible();
        assertThat(secondPhoto).isHidden();
        assertThat(firstVideo).isHidden();


        carousel.locator(".next-button").click();

        assertThat(firstPhoto).isHidden();
        assertThat(secondPhoto).isVisible();
        assertThat(firstVideo).isHidden();


        carousel.locator(".next-button").click();

        assertThat(firstPhoto).isHidden();
        assertThat(secondPhoto).isHidden();
        assertThat(firstVideo).isVisible();

        assertThat(carousel.locator(".next-button")).isHidden();


    }


    @Test
    public void testCounterIncreasesWhenNavigatingToNextPhoto() {
        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("This is a test title");
        page.locator("#new-photo").setInputFiles(new Path[]{
                Paths.get("src/test/resources/test-image.png.jpg"),
                Paths.get("src/test/resources/test-image.png.jpg")});

        page.locator("#new-video").setInputFiles(new Path[]{
                Paths.get("src/test/resources/test-video.mp4")});


        page.locator("#new-post-content").fill("This is my test content");
        page.locator("#submit-new-post").click();


        browserHelper.visit(("/posts"));

        Locator carousel = page.locator(".carousel").first();
        Locator counter = carousel.locator(".slide-counter");


        Locator firstPhoto = carousel.locator(".carousel-slide").nth(0);
        Locator secondPhoto = carousel.locator(".carousel-slide").nth(1);
        Locator firstVideo = carousel.locator(".carousel-slide").nth(2);

        assertThat(firstPhoto).isVisible();
        assertThat(secondPhoto).isHidden();
        assertThat(firstVideo).isHidden();


        assertThat(counter).hasText("1/3");

        carousel.locator(".next-button").click();

        assertThat(counter).hasText("2/3");


    }

    @Test
    public void testThatBothArrowsHiddenForSinglePhotoAndCounterIsHidden() {
        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("this is a test title");
        page.locator("#new-photo").setInputFiles(new Path[]{
                Paths.get("src/test/resources/test-image.png.jpg")});

        page.locator("#submit-new-post").click();

        Locator carousel = page.locator(".carousel").first();
        Locator counter = carousel.locator(".slide-counter");


        assertThat(carousel.locator(".next-button")).isHidden();
        assertThat(carousel.locator(".prev-button")).isHidden();
        assertThat(counter).isHidden();

    }

    @Test
    public void testThatBothArrowsHiddenForOnlyContentAndCounterIsHidden() {
        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("this is a test title");
        page.locator("#new-post-content").fill("this is the test content");
        page.locator("#submit-new-post").click();

        Locator carousel = page.locator(".carousel").first();
        Locator counter = carousel.locator(".slide-counter");


        assertThat(carousel.locator(".next-button")).isHidden();
        assertThat(carousel.locator(".prev-button")).isHidden();
        assertThat(counter).isHidden();

    }


    @Test
    public void testVideoStopsPLayingWhenClickingNext() {
        browserHelper.visit("/posts_page");

        page.locator("#new-title-content").fill("This is a test title");
        page.locator("#new-photo").setInputFiles(new Path[]{
                Paths.get("src/test/resources/test-image.png.jpg")});

        page.locator("#new-video").setInputFiles(new Path[]{
                Paths.get("src/test/resources/test-video.mp4"),
                Paths.get("src/test/resources/test-video.mp4")});


        page.locator("#new-post-content").fill("This is my test content");
        page.locator("#submit-new-post").click();


        browserHelper.visit(("/posts"));

        Locator carousel = page.locator(".carousel").first();
        Locator video = carousel.locator("video");


        Locator firstPhoto = carousel.locator(".carousel-slide").nth(0);
        Locator secondVideo = carousel.locator(".carousel-slide").nth(1);
        Locator thirdVideo = carousel.locator(".carousel-slide").nth(2);

        assertThat(firstPhoto).isVisible();
        assertThat(secondVideo).isHidden();
        assertThat(thirdVideo).isHidden();

        carousel.locator(".next-button").click();

        assertThat(firstPhoto).isHidden();
        assertThat(secondVideo).isVisible();
        assertThat(thirdVideo).isHidden();

        secondVideo.evaluate("video => video.play()");
        assertThat(secondVideo).hasJSProperty("paused", false);

        carousel.locator(".next-button").click();


        assertThat(secondVideo).hasJSProperty("paused", true);
        assertThat(secondVideo).isHidden();
        assertThat(thirdVideo).isVisible();
    }



}