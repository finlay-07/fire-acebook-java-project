package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Friendship;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.Story;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.FriendshipRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.StoryRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// RANDOM_PORT starts the app on a free port for these tests, so you don't need to run it yourself
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class StoryTest {
    @LocalServerPort
    int port;

    @Autowired
    public UserRepository userRepository;

    @Autowired
    public StoryRepository storyRepository;

    @Autowired
    public FriendshipRepository friendshipRepository;

    @Autowired
    public PostRepository postRepository;

    BrowserHelper browserHelper;
    Page page;
    User testUser;

    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();

        // The test user is always signed in (see TestSecurityConfiguration), so their email must match
        testUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        userRepository.save(testUser);
    }

    @AfterEach
    public void tearDown() {
        // Children first, then the users they belong to
        storyRepository.deleteAll();
        friendshipRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();

        browserHelper.close();
    }

    // ---------- helpers ----------

    // Saves an active (not yet expired) text story straight into the database
    private Story saveStory(User owner, String text) {
        Story story = new Story(text, "#1e3a2f");
        story.setUser(owner);
        return storyRepository.save(story);
    }

    // Saves a story whose 24 hours are already up
    private Story saveExpiredStory(User owner, String text) {
        Story story = new Story(text, "#1e3a2f");
        story.setUser(owner);
        story.setExpiresAt(LocalDateTime.now().minusHours(1));
        return storyRepository.save(story);
    }

    private void makeFriends(User a, User b) {
        friendshipRepository.save(new Friendship(a, b, "accepted"));
        friendshipRepository.save(new Friendship(b, a, "accepted"));
    }

    // The text card panel is hidden until its tab is clicked
    private void switchToTextCardTab() {
        page.locator("label[for='mode-text']").click();
    }

    private void submitStoryForm() {
        page.locator("#submit-new-post").click();
        page.waitForLoadState();
    }

    // =====================================================================
    // CREATING A STORY
    // =====================================================================

    @Test
    public void testCreateStoryPageLoads() {
        browserHelper.visit("/story/new");

        assertThat(page.locator("h1")).hasText("Create your story");
        assertThat(page.locator("#submit-new-post")).isVisible();
    }

    @Test
    public void testUserCanCreateATextStory() {
        browserHelper.visit("/story/new");
        switchToTextCardTab();
        page.locator("#new-post-content").fill("My very first story");
        submitStoryForm();

        // Wait until we're back on the feed, then check the database
        assertThat(page).hasURL(Pattern.compile(".*/posts$"));
        List<Story> stories = storyRepository.findAllByUserIdOrderByCreatedAtDesc(testUser.getId());
        assertEquals(1, stories.size());
        assertEquals("My very first story", stories.get(0).getText());
        assertNull(stories.get(0).getMediaUrl());
    }

    @Test
    public void testTextStoryHasTheDefaultBackgroundColour() {
        browserHelper.visit("/story/new");
        switchToTextCardTab();
        page.locator("#new-post-content").fill("Default colour story");
        submitStoryForm();

        assertThat(page).hasURL(Pattern.compile(".*/posts$"));
        Story saved = storyRepository.findAllByUserIdOrderByCreatedAtDesc(testUser.getId()).get(0);
        assertEquals("#1e3a2f", saved.getBackgroundColour());
    }

    @Test
    public void testUserCanChooseABackgroundColour() {
        browserHelper.visit("/story/new");
        switchToTextCardTab();
        page.locator("#story-colour").fill("#ff0000");
        page.locator("#new-post-content").fill("Red story");
        submitStoryForm();

        assertThat(page).hasURL(Pattern.compile(".*/posts$"));
        Story saved = storyRepository.findAllByUserIdOrderByCreatedAtDesc(testUser.getId()).get(0);
        assertEquals("#ff0000", saved.getBackgroundColour());
    }

    @Test
    public void testTextStoryIsTrimmed() {
        browserHelper.visit("/story/new");
        switchToTextCardTab();
        page.locator("#new-post-content").fill("   padded story   ");
        submitStoryForm();

        assertThat(page).hasURL(Pattern.compile(".*/posts$"));
        Story saved = storyRepository.findAllByUserIdOrderByCreatedAtDesc(testUser.getId()).get(0);
        assertEquals("padded story", saved.getText());
    }

    @Test
    public void testUserCanCreateAPhotoStory() {
        browserHelper.visit("/story/new");
        page.locator("#story-media").setInputFiles(Paths.get("src/test/resources/test-image.png.jpg"));
        submitStoryForm();

        assertThat(page).hasURL(Pattern.compile(".*/posts$"));
        Story saved = storyRepository.findAllByUserIdOrderByCreatedAtDesc(testUser.getId()).get(0);
        assertNotNull(saved.getMediaUrl());
        assertTrue(saved.getMediaUrl().startsWith("/uploads/"));
        assertTrue(saved.getMediaUrl().endsWith("test-image.png.jpg"));
    }

    @Test
    public void testUserCanCreateAVideoStory() {
        browserHelper.visit("/story/new");
        page.locator("#story-media").setInputFiles(Paths.get("src/test/resources/test-video.mp4"));
        submitStoryForm();

        assertThat(page).hasURL(Pattern.compile(".*/posts$"));
        Story saved = storyRepository.findAllByUserIdOrderByCreatedAtDesc(testUser.getId()).get(0);
        assertTrue(saved.getMediaUrl().endsWith("test-video.mp4"));
    }

    @Test
    public void testPhotoStoryCanHaveACaption() {
        browserHelper.visit("/story/new");
        page.locator("#story-media").setInputFiles(Paths.get("src/test/resources/test-image.png.jpg"));
        switchToTextCardTab();
        page.locator("#new-post-content").fill("Look at this!");
        submitStoryForm();

        assertThat(page).hasURL(Pattern.compile(".*/posts$"));
        Story saved = storyRepository.findAllByUserIdOrderByCreatedAtDesc(testUser.getId()).get(0);
        assertNotNull(saved.getMediaUrl());
        assertEquals("Look at this!", saved.getText());
    }

    @Test
    public void testNewStoryExpiresAfter24Hours() {
        browserHelper.visit("/story/new");
        switchToTextCardTab();
        page.locator("#new-post-content").fill("Gone tomorrow");
        submitStoryForm();

        assertThat(page).hasURL(Pattern.compile(".*/posts$"));
        Story saved = storyRepository.findAllByUserIdOrderByCreatedAtDesc(testUser.getId()).get(0);
        // roughly 24 hours (allow a little wiggle room either side)
        assertTrue(saved.getExpiresAt().isAfter(saved.getCreatedAt().plusHours(23)));
        assertTrue(saved.getExpiresAt().isBefore(saved.getCreatedAt().plusHours(25)));
    }

    @Test
    public void testEmptyStoryIsNotCreated() {
        browserHelper.visit("/story/new");
        submitStoryForm();

        // Sent back to the form, and nothing was saved
        assertThat(page).hasURL(Pattern.compile(".*/story/new$"));
        assertEquals(0, storyRepository.count());
    }

    @Test
    public void testWhitespaceOnlyStoryIsNotCreated() {
        browserHelper.visit("/story/new");
        switchToTextCardTab();
        page.locator("#new-post-content").fill("     ");
        submitStoryForm();

        assertThat(page).hasURL(Pattern.compile(".*/story/new$"));
        assertEquals(0, storyRepository.count());
    }

    @Test
    public void testCancelButtonGoesBackToFeed() {
        browserHelper.visit("/story/new");
        page.locator("a.story-cancel-btn").click();

        assertThat(page).hasURL(Pattern.compile(".*/posts$"));
        assertEquals(0, storyRepository.count());
    }

    // =====================================================================
    // VIEWING A STORY
    // =====================================================================

    @Test
    public void testViewStoryShowsOwnerNameAndText() {
        saveStory(testUser, "Hello from my story");

        browserHelper.visit("/" + testUser.getId() + "/story");

        assertThat(page.locator("#other-user-name")).hasText(testUser.getUsername());
        assertThat(page.locator(".story-viewer-card:visible")).containsText("Hello from my story");
    }

    @Test
    public void testViewStoryShowsAPhotoStory() {
        Story story = new Story("/images/default-avatar.png");
        story.setUser(testUser);
        storyRepository.save(story);

        browserHelper.visit("/" + testUser.getId() + "/story");

        assertThat(page.locator(".story-viewer-card:visible img.post-photos"))
                .hasAttribute("src", "/images/default-avatar.png");
    }

    @Test
    public void testViewStoryShowsACaptionUnderAPhoto() {
        Story story = new Story("/images/default-avatar.png");
        story.setText("Caption under photo");
        story.setUser(testUser);
        storyRepository.save(story);

        browserHelper.visit("/" + testUser.getId() + "/story");

        assertThat(page.locator(".story-media-caption")).hasText("Caption under photo");
    }

    @Test
    public void testViewStoryShowsAVideoStory() {
        Story story = new Story("/uploads/some-video.mp4");
        story.setUser(testUser);
        storyRepository.save(story);

        browserHelper.visit("/" + testUser.getId() + "/story");

        // .mp4 ends up in a <video>, not an <img>
        assertThat(page.locator("video.video-display")).hasCount(1);
        assertThat(page.locator("img.post-photos")).hasCount(0);
    }

    @Test
    public void testStoryCounterShowsPositionAndTotal() {
        saveStory(testUser, "Only story");

        browserHelper.visit("/" + testUser.getId() + "/story");

        assertThat(page.locator(".story-viewer-card:visible .story-counter")).hasText("1 / 1");
    }

    @Test
    public void testNextButtonMovesToTheNextStoryOldestFirst() throws InterruptedException {
        saveStory(testUser, "First story");
        Thread.sleep(50); // make sure the two stories get different created_at times
        saveStory(testUser, "Second story");

        browserHelper.visit("/" + testUser.getId() + "/story");

        // Oldest story plays first
        assertThat(page.locator(".story-viewer-card:visible")).containsText("First story");
        assertThat(page.locator(".story-viewer-card:visible .story-counter")).hasText("1 / 2");

        page.locator("label.story-cancel-btn", new Page.LocatorOptions().setHasText("Next")).click();

        assertThat(page.locator(".story-viewer-card:visible")).containsText("Second story");
        assertThat(page.locator(".story-viewer-card:visible .story-counter")).hasText("2 / 2");
    }

    @Test
    public void testPrevButtonGoesBackToThePreviousStory() throws InterruptedException {
        saveStory(testUser, "First story");
        Thread.sleep(50);
        saveStory(testUser, "Second story");

        browserHelper.visit("/" + testUser.getId() + "/story");
        page.locator("label.story-cancel-btn", new Page.LocatorOptions().setHasText("Next")).click();
        page.locator("label.story-nav-btn", new Page.LocatorOptions().setHasText("Prev")).click();

        assertThat(page.locator(".story-viewer-card:visible")).containsText("First story");
    }

    @Test
    public void testDoneButtonOnLastStoryGoesBackToFeed() {
        saveStory(testUser, "Only story");

        browserHelper.visit("/" + testUser.getId() + "/story");
        page.locator("a.story-cancel-btn", new Page.LocatorOptions().setHasText("Done")).click();

        assertThat(page).hasURL(Pattern.compile(".*/posts$"));
    }

    @Test
    public void testViewingAUserWithNoStoriesRedirectsToFeed() {
        browserHelper.visit("/" + testUser.getId() + "/story");

        assertThat(page).hasURL(Pattern.compile(".*/posts$"));
    }

    @Test
    public void testExpiredStoryCannotBeViewed() {
        saveExpiredStory(testUser, "Too old");

        browserHelper.visit("/" + testUser.getId() + "/story");

        assertThat(page).hasURL(Pattern.compile(".*/posts$"));
    }

    @Test
    public void testOnlyActiveStoriesAreShownWhenSomeHaveExpired() {
        saveExpiredStory(testUser, "Too old");
        saveStory(testUser, "Still fresh");

        browserHelper.visit("/" + testUser.getId() + "/story");

        assertThat(page.locator(".story-viewer-card:visible")).containsText("Still fresh");
        assertThat(page.locator(".story-viewer-card:visible .story-counter")).hasText("1 / 1");
    }

    // =====================================================================
    // STORIES ON THE FEED (the carousel along the top of /posts)
    // =====================================================================

    @Test
    public void testNoStoryCarouselWhenThereAreNoStories() {
        browserHelper.visit("/posts");

        assertThat(page.locator(".stories-carousel")).hasCount(0);
    }

    @Test
    public void testOwnActiveStoryAppearsInTheCarousel() {
        saveStory(testUser, "Mine");

        browserHelper.visit("/posts");

        assertThat(page.locator(".story-ring")).hasCount(1);
        assertThat(page.locator(".story-ring")).containsText(testUser.getUsername());
    }

    @Test
    public void testExpiredStoryDoesNotAppearInTheCarousel() {
        saveExpiredStory(testUser, "Too old");

        browserHelper.visit("/posts");

        assertThat(page.locator(".story-ring")).hasCount(0);
    }

    @Test
    public void testAFriendsStoryAppearsInTheCarousel() {
        User friend = userRepository.save(new User("friend@example.com"));
        makeFriends(testUser, friend);
        saveStory(friend, "Friend's story");

        browserHelper.visit("/posts");

        assertThat(page.locator(".story-ring")).containsText("friend@example.com");
    }

    @Test
    public void testANonFriendsStoryDoesNotAppearInTheCarousel() {
        User stranger = userRepository.save(new User("stranger@example.com"));
        saveStory(stranger, "Stranger's story");

        browserHelper.visit("/posts");

        assertThat(page.locator(".story-ring")).hasCount(0);
    }

    @Test
    public void testPendingFriendRequestDoesNotRevealTheirStory() {
        User requester = userRepository.save(new User("requester@example.com"));
        friendshipRepository.save(new Friendship(requester, testUser, "pending"));
        saveStory(requester, "Not friends yet");

        browserHelper.visit("/posts");

        assertThat(page.locator(".story-ring")).hasCount(0);
    }

    @Test
    public void testEachPersonAppearsOnlyOnceInTheCarousel() throws InterruptedException {
        saveStory(testUser, "One");
        Thread.sleep(50);
        saveStory(testUser, "Two");

        browserHelper.visit("/posts");

        assertThat(page.locator(".story-ring")).hasCount(1);
    }

    @Test
    public void testClickingAStoryRingOpensThatUsersStory() {
        User friend = userRepository.save(new User("friend@example.com"));
        makeFriends(testUser, friend);
        saveStory(friend, "Friend's story");

        browserHelper.visit("/posts");
        page.locator(".story-ring").click();

        assertThat(page).hasURL(Pattern.compile(".*/" + friend.getId() + "/story$"));
        assertThat(page.locator(".story-viewer-card:visible")).containsText("Friend's story");
    }

    // =====================================================================
    // NAVBAR AVATAR RING
    // =====================================================================

    @Test
    public void testNavbarAvatarHasARingWhenUserHasAnActiveStory() {
        saveStory(testUser, "Mine");

        browserHelper.visit("/posts");

        assertThat(page.locator(".nav-avatar.has-story-ring")).hasCount(1);
    }

    @Test
    public void testNavbarAvatarHasNoRingWhenUserHasNoStory() {
        browserHelper.visit("/posts");

        assertThat(page.locator(".nav-avatar")).hasCount(1);
        assertThat(page.locator(".nav-avatar.has-story-ring")).hasCount(0);
    }

    @Test
    public void testNavbarAvatarHasNoRingWhenTheStoryHasExpired() {
        saveExpiredStory(testUser, "Too old");

        browserHelper.visit("/posts");

        assertThat(page.locator(".nav-avatar.has-story-ring")).hasCount(0);
    }

    @Test
    public void testClickingNavbarAvatarWithAStoryOpensYourStory() {
        saveStory(testUser, "Mine");

        browserHelper.visit("/posts");
        page.locator(".nav-avatar.has-story-ring").click();

        assertThat(page).hasURL(Pattern.compile(".*/" + testUser.getId() + "/story$"));
    }

    @Test
    public void testClickingNavbarAvatarWithoutAStoryOpensMyProfile() {
        browserHelper.visit("/posts");
        page.locator(".nav-avatar").click();

        assertThat(page).hasURL(Pattern.compile(".*/myprofile$"));
    }
}