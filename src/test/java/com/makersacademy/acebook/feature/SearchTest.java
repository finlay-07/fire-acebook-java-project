package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
import com.makersacademy.acebook.repository.LikesRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SearchTest {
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
    User testUser;
    User testUser2;

    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();

        testUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        userRepository.save(testUser);
        testUser2 = new User("seconduser@test.com");
        userRepository.save(testUser2);

        Post firstPost = new Post();
        firstPost.setUser(testUser);
        firstPost.setTitle("Title 1");
        firstPost.setContent("Description 1");
        postRepository.save(firstPost);

        Post secondPost = new Post();
        secondPost.setUser(testUser);
        secondPost.setTitle("Title 2");
        secondPost.setContent("Description 2");
        postRepository.save(secondPost);

        Post thirdPost = new Post();
        thirdPost.setUser(testUser2);
        thirdPost.setTitle("Title 3");
        thirdPost.setContent("Description 3");
        postRepository.save(thirdPost);
    }

    @AfterEach
    public void tearDown() {
        likesRepository.deleteAll();
        commentRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();
        browserHelper.close();
    }

    // Searching by title
    @Test
    public void testSearchByKeyword() {
        browserHelper.visit("/posts");
        page.locator("input[name='keyword']").fill("Title 1");
        page.locator(".search-form button").click();

        assertThat(page.locator("body")).containsText("Description 1");
        assertThat(page.locator("body")).not().containsText("Description 2");
    }

    // Searching by description
    @Test
    public void testSearchByDescription() {
        browserHelper.visit("/posts");
        page.locator("input[name='keyword']").fill("Description 1");
        page.locator(".search-form button").click();
        assertThat(page.locator("body")).containsText("Title 1");
        assertThat(page.locator("body")).not().containsText("Title 2");
    }

    // Searching by user
    @Test
    public void testSearchByUser() {
        browserHelper.visit("/posts");
        page.locator("select[name='username']").selectOption(testUser.getUsername());
        page.locator(".search-form button").click();
        assertThat(page.locator("body")).containsText("Description 1");
        assertThat(page.locator("body")).containsText("Description 2");
        assertThat(page.locator("body")).not().containsText("Description 3");



    }
}
