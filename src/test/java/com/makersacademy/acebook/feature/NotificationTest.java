package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Notification;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.NotificationRepository;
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

import java.time.LocalDateTime;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class NotificationTest {

    @LocalServerPort
    int port;

    @Autowired
    public UserRepository userRepository;
    @Autowired
    public PostRepository postRepository;
    @Autowired
    public NotificationRepository notificationRepository;

    BrowserHelper browserHelper;
    Page page;

    User testUser;
    User testUser2;

    Post firstPost;
    Post secondPost;
    Post thirdPost;

    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();

        testUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        userRepository.save(testUser);

        testUser2 = new User("seconduser@test.com");
        userRepository.save(testUser2);

        firstPost = new Post();
        firstPost.setUser(testUser);
        firstPost.setTitle("Title 1");
        firstPost.setContent("Description 1");
        postRepository.save(firstPost);

        secondPost = new Post();
        secondPost.setUser(testUser);
        secondPost.setTitle("Title 2");
        secondPost.setContent("Description 2");
        postRepository.save(secondPost);

        thirdPost = new Post();
        thirdPost.setUser(testUser2);
        thirdPost.setTitle("Title 3");
        thirdPost.setContent("Description 3");
        postRepository.save(thirdPost);

        createNotification(
                testUser, testUser2, firstPost, "like", false, LocalDateTime.now()
        );

        createNotification(
                testUser, testUser2, firstPost, "comment", false, LocalDateTime.now().minusHours(1)
        );

        createNotification(
                testUser, testUser2, secondPost, "save", true, LocalDateTime.now().minusHours(2)
        );
    }

    private Notification createNotification(
            User recipient,
            User causer,
            Post post,
            String type,
            boolean read,
            LocalDateTime createdAt
    ) {
        Notification notification = new Notification();

        notification.setRecipientId(recipient.getId());
        notification.setCauserId(causer.getId());
        notification.setPostId(post.getId());
        notification.setType(type);
        notification.setRead(read);
        notification.setCreatedAt(createdAt);
        return notificationRepository.save(notification);
    }


    @AfterEach
    public void tearDown() {
        notificationRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();
        browserHelper.close();
    }

    // testing that a notification is displayed
    @Test
    public void testNotificationDisplayed() {
        browserHelper.visit("/notifications");
        // checking that the page has the correct types and text
        assertThat(page.locator(".notification-box")).hasCount(3);
        assertThat(page.locator(".notification-list")).containsText("liked your post");
        assertThat(page.locator(".notification-list")).containsText("commented on your post");
        assertThat(page.locator(".notification-list")).containsText("saved your post");
        // checking the username is correct
        assertThat(page.locator(".notification-text strong").first()).hasText(testUser2.getUsername());
        // checking the unread count is correct
        assertThat(page.locator(".notification-count span").last()).hasText("2");
    }


    // test marking all as read works
    @Test
    public void testMarkAllAsReadButtonWorks() {
        browserHelper.visit("/notifications");
        page.locator(".mark-all-read").click();
        assertThat(page.locator(".notification-box.unread")).hasCount(0);
        assertThat(page.locator(".notification-box")).hasCount(3);
        assertThat(page.locator(".notification-count span").last()).hasText("0");
        // checking the button is disabled
        assertThat(page.locator(".mark-all-read")).isDisabled();
    }
}
