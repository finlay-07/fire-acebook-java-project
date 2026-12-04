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
public class FriendsTest {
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

    @Test
    public void userCanAddAFriend() {
        User friend = userRepository.save(new User("friend@example.com"));

        browserHelper.visit("/friends");
        page.locator("#add-friend-" + friend.getId()).click();

        assertThat(page.locator("#add-friend-" + friend.getId())).hasCount(0);
    }
    @Test
    public void friendShowsOnMyProfile() {
        User friend = userRepository.save(new User("friend@example.com"));

        browserHelper.visit("/friends");
        page.locator("#add-friend-" + friend.getId()).click();

        browserHelper.visit("/myprofile");
        page.locator("#my-friends-summary").click();

        assertThat(page.locator("#my-friends-list")).containsText("friend@example.com");
    }
    @Test
    public void userCanRemoveAFriend() {
        User friend = userRepository.save(new User("friend@example.com"));

        browserHelper.visit("/friends");
        page.locator("#add-friend-" + friend.getId()).click();

        browserHelper.visit("/myprofile");
        page.locator("#my-friends-summary").click();
        page.locator("#remove-friend-" + friend.getId()).click();

        browserHelper.visit("/friends");
        assertThat(page.locator("#add-friend-" + friend.getId())).isVisible();
    }
}