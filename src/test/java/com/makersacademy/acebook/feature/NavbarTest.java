package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.User;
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
    public class NavbarTest {
        @LocalServerPort
        int port;

        @Autowired
        UserRepository userRepository;
        BrowserHelper browserHelper;
        Page page;


        @BeforeEach
        public void setup() {
            browserHelper = new BrowserHelper(port);
            page = browserHelper.page();
            userRepository.save(new User(TestSecurityConfiguration.TEST_USER_EMAIL));
        }

        @AfterEach
        public void tearDown() {
            userRepository.deleteAll();
            browserHelper.close();
        }

//        @Test
//        public void likesLinkGoesToLikesPage() {
//            browserHelper.visit("/posts");
//            page.locator("#navbar a", new Page.LocatorOptions().setHasText("Likes")).click();
//            assertThat(page).hasURL(browserHelper.url("/posts_likes"));
//        }
    }