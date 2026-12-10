package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Block;
import com.makersacademy.acebook.model.Friendship;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.BlockRepository;
import com.makersacademy.acebook.repository.FriendshipRepository;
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

    @Autowired
    FriendshipRepository friendshipRepository;

    @Autowired
    BlockRepository blockRepository;

    BrowserHelper browserHelper;
    Page page;
    User currentUser;

    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();
        currentUser = userRepository.save(new User(TestSecurityConfiguration.TEST_USER_EMAIL));
    }

    @AfterEach
    public void tearDown() {
        userRepository.deleteAll();
        browserHelper.close();
    }

    @Test
    public void userCanSendAFriendRequest() {
        User friend = userRepository.save(new User("friend@example.com"));

        browserHelper.visit("/friends");
        page.locator("#add-friend-" + friend.getId()).click();

        assertThat(page.locator("#add-friend-" + friend.getId())).hasCount(0);
    }

    @Test
    public void userCanAcceptAFriendRequest() {
        User friend = userRepository.save(new User("friend@example.com"));
        // pretend the friend sent the current user a request
        friendshipRepository.save(new Friendship(friend, currentUser, "pending"));

        browserHelper.visit("/myprofile");
        page.locator("#friend-requests-summary").click();
        page.locator("#accept-friend-" + friend.getId()).click();

        page.locator("#my-friends-summary").click();
        assertThat(page.locator("#my-friends-list")).containsText("friend@example.com");
    }

    @Test
    public void userCanDeclineAFriendRequest() {
        User friend = userRepository.save(new User("friend@example.com"));
        friendshipRepository.save(new Friendship(friend, currentUser, "pending"));

        browserHelper.visit("/myprofile");
        page.locator("#friend-requests-summary").click();
        page.locator("#decline-friend-" + friend.getId()).click();

        assertThat(page.locator("#decline-friend-" + friend.getId())).hasCount(0);
    }

    @Test
    public void userCanRemoveAFriend() {
        User friend = userRepository.save(new User("friend@example.com"));
        // they're already friends both ways
        friendshipRepository.save(new Friendship(currentUser, friend, "accepted"));
        friendshipRepository.save(new Friendship(friend, currentUser, "accepted"));

        browserHelper.visit("/myprofile");
        page.locator("#my-friends-summary").click();
        page.locator("#remove-friend-" + friend.getId()).click();

        browserHelper.visit("/friends");
        assertThat(page.locator("#add-friend-" + friend.getId())).isVisible();
    }
    @Test
    public void userCanBlockSomeoneFromFindFriends() {
        User stranger = userRepository.save(new User("stranger@example.com"));

        browserHelper.visit("/friends");
        page.locator("#block-user-" + stranger.getId()).click();

        // they should be in blocked users on the profile
        page.locator("#blocked-users-summary").click();
        assertThat(page.locator("#blocked-users-list")).containsText("stranger@example.com");

        // and gone from find friends
        browserHelper.visit("/friends");
        assertThat(page.locator("#add-friend-" + stranger.getId())).hasCount(0);
    }

    @Test
    public void blockingAFriendRemovesTheFriendship() {
        User friend = userRepository.save(new User("friend@example.com"));
        friendshipRepository.save(new Friendship(currentUser, friend, "accepted"));
        friendshipRepository.save(new Friendship(friend, currentUser, "accepted"));

        browserHelper.visit("/myprofile");
        page.locator("#my-friends-summary").click();
        page.locator("#block-user-" + friend.getId()).click();

        page.locator("#my-friends-summary").click();
        assertThat(page.locator("#my-friends-list")).not().containsText("friend@example.com");
    }

    @Test
    public void userCanUnblockSomeone() {
        User blocked = userRepository.save(new User("blocked@example.com"));
        blockRepository.save(new Block(currentUser, blocked));

        browserHelper.visit("/myprofile");
        page.locator("#blocked-users-summary").click();
        page.locator("#unblock-user-" + blocked.getId()).click();

        browserHelper.visit("/friends");
        assertThat(page.locator("#add-friend-" + blocked.getId())).isVisible();
    }
}