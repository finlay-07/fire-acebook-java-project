package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.LikesRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LikesTest {
    @LocalServerPort
    int port;

    @Autowired
    UserRepository userRepository;
    @Autowired
    PostRepository postRepository;
    @Autowired
    LikesRepository likesRepository;
    BrowserHelper browserHelper;
    Page page;
    User testUser;
    Post testPost;


    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();

        testUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        userRepository.save(testUser);

        testPost = new Post();
        testPost.setUser(testUser);
        testPost.setContent("This is a test post");

        postRepository.save(testPost);
    }


    @AfterEach
    public void tearDown() {

        likesRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();
        browserHelper.close();
    }


    // Testing a user can like and unlike a post
    @Test
    public void userCanLikeAPost() {
        browserHelper.visit("/posts");
        Locator post = page.locator("#post-" + testPost.getId());
        post.locator("form").first().locator("button").click();
        assertEquals(1, likesRepository.countByPostId(testPost.getId())
        );
    }

    @Test
    public void userCanUnlikeAPost() {
        browserHelper.visit("/posts");
        Locator post = page.locator("#post-" + testPost.getId());
        post.locator("form").first().locator("button").click();
        post.locator("form").first().locator("button").click();
        assertEquals(0, likesRepository.countByPostId(testPost.getId())
        );
    }

    @Test
    public void countOfLikesAppear() {
        browserHelper.visit("/posts");
        Locator post = page.locator("#post-" + testPost.getId());
        post.locator("form").first().locator("button").click();
        assertThat(post.locator(".likes-count")).hasText("1 likes");
    }

    @Test
    public void countOfLikesAppearWhenUnliked() {
        browserHelper.visit("/posts");
        Locator post = page.locator("#post-" + testPost.getId());
        post.locator("form").first().locator("button").click();
        post.locator("form").first().locator("button").click();
        assertThat(post.locator(".likes-count")).hasText("0 likes");
    }
//        String newPostContent = faker.lorem().sentence();
//        browserHelper.visit("/posts");
//
//        page.locator("#new-post-content").fill(newPostContent);
//        page.locator("#submit-new-post").click();
//
//        long newPostId = testPost.getId() + 1;


//        @Test
//        public void likesLinkGoesToLikesPage() {
//            browserHelper.visit("/posts");
//            page.locator("#navbar a", new Page.LocatorOptions().setHasText("Likes")).click();
//            assertThat(page).hasURL(browserHelper.url("/posts_likes"));
//        }
}
