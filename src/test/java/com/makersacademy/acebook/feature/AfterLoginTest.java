package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// After someone signs in through Zitadel, the app sends them to /users/after-login.
// These tests visit that page directly as the signed-in test user.
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AfterLoginTest {
    @LocalServerPort
    int port;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PostRepository postRepository;

    BrowserHelper browserHelper;
    Page page;

    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();
    }

    @AfterEach
    public void tearDown() {
        postRepository.deleteAll();
        userRepository.deleteAll();
        browserHelper.close();
    }

    @Test
    public void afterLoginTakesUserToPostsAndGreetsThem() {
        browserHelper.visit("/users/after-login");

        assertThat(page).hasURL(browserHelper.url("/posts"));
        assertThat(page.locator("#flash-message")).hasText("Hello, you are logged in as " + TestSecurityConfiguration.TEST_USER_EMAIL);
    }

    @Test
    public void afterLoginCreatesUserOnlyOnce() {
        browserHelper.visit("/users/after-login");
        browserHelper.visit("/users/after-login");

        assertTrue(userRepository.findUserByUsername(TestSecurityConfiguration.TEST_USER_EMAIL).isPresent());
        assertEquals(1, userRepository.count());
    }
}
