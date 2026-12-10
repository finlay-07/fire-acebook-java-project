package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.CommentLike;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.Reaction;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentLikesRepository;
import com.makersacademy.acebook.repository.CommentRepository;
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
import com.microsoft.playwright.Locator;

import java.util.Optional;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CommentLikesTest {
    @LocalServerPort
    int port;

    @Autowired UserRepository userRepository;
    @Autowired PostRepository postRepository;
    @Autowired CommentRepository commentRepository;
    @Autowired CommentLikesRepository commentLikesRepository;

    BrowserHelper browserHelper;
    Page page;
    User testUser;
    Post testPost;
    Comment testComment;

    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();

        // the signed-in user (see TestSecurityConfiguration)
        testUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        userRepository.save(testUser);

        testPost = new Post();
        testPost.setUser(testUser);
        testPost.setTitle("Reactions post");
        testPost.setContent("React to my comment");
        postRepository.save(testPost);

        testComment = commentRepository.save(new Comment("Nice post", testPost, testUser));
    }

    @AfterEach
    public void tearDown() {
        // reactions first, because they point at comments and users
        commentLikesRepository.deleteAll();
        commentRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();
        browserHelper.close();
    }

    // opens the emoji bar under the test comment and clicks one reaction
    private void react(String reactionId) {
        page.locator("#react-comment-" + testComment.getId()).hover();
        page.locator("#react-" + reactionId + "-" + testComment.getId()).click();
    }

    @Test
    public void testCommentShowsReactButtonBeforeAnyoneReacts() {
        browserHelper.visit("/posts");

        assertThat(page.locator("#react-comment-" + testComment.getId())).hasText("React");
        assertThat(page.locator("#comment-reactions-" + testComment.getId())).hasText("");
    }

    @Test
    public void testEmojiBarOnlyShowsOnHover() {
        browserHelper.visit("/posts");

        // hidden at first
        assertThat(page.locator("#react-dolphin-" + testComment.getId())).isHidden();

        // appears when hovering React
        page.locator("#react-comment-" + testComment.getId()).hover();
        assertThat(page.locator("#react-dolphin-" + testComment.getId())).isVisible();
    }

    @Test
    public void testUserCanReactToAComment() {
        browserHelper.visit("/posts");
        react("dolphin");

        // button shows your reaction in red, and the count appears
        assertThat(page.locator("#react-comment-" + testComment.getId())).containsText("Dolphin");
        assertThat(page.locator("#react-comment-" + testComment.getId())).hasClass(Pattern.compile("reacted"));
        assertThat(page.locator("#comment-reactions-" + testComment.getId())).containsText("🐬 1");
    }

    @Test
    public void testReactionIsSavedInTheDatabase() {
        browserHelper.visit("/posts");
        react("joker");
        assertThat(page.locator("#react-comment-" + testComment.getId())).containsText("Joker");   // waits for the reload

        Optional<CommentLike> saved =
                commentLikesRepository.findByUserIdAndCommentId(testUser.getId(), testComment.getId());

        assertTrue(saved.isPresent());
        assertEquals(Reaction.JOKER, saved.get().getReaction());
    }

    @Test
    public void testPickingADifferentReactionSwapsIt() {
        browserHelper.visit("/posts");
        react("laugh");
        assertThat(page.locator("#react-comment-" + testComment.getId())).containsText("Haha");

        react("joker");

        assertThat(page.locator("#react-comment-" + testComment.getId())).containsText("Joker");
        assertThat(page.locator("#comment-reactions-" + testComment.getId())).containsText("🃏 1");
        assertThat(page.locator("#comment-reactions-" + testComment.getId())).not().containsText("😂");

        // still only one reaction in the database, not two
        assertEquals(1, commentLikesRepository.findByCommentId(testComment.getId()).size());
    }

    @Test
    public void testPickingTheSameReactionAgainRemovesIt() {
        browserHelper.visit("/posts");
        react("heart");
        assertThat(page.locator("#react-comment-" + testComment.getId())).containsText("Love");

        react("heart");

        assertThat(page.locator("#react-comment-" + testComment.getId())).hasText("React");
        assertThat(page.locator("#comment-reactions-" + testComment.getId())).not().containsText("❤️");
        assertTrue(commentLikesRepository
                .findByUserIdAndCommentId(testUser.getId(), testComment.getId()).isEmpty());
    }

    @Test
    public void testChosenReactionIsHighlightedInTheEmojiBar() {
        browserHelper.visit("/posts");
        react("wow");
        assertThat(page.locator("#react-comment-" + testComment.getId())).containsText("Wow");

        page.locator("#react-comment-" + testComment.getId()).hover();

        assertThat(page.locator("#react-wow-" + testComment.getId())).hasClass(Pattern.compile("chosen"));
        assertThat(page.locator("#react-sad-" + testComment.getId())).not().hasClass(Pattern.compile("chosen"));
    }

    @Test
    public void testCountsAddUpReactionsFromDifferentUsers() {
        // another user has already reacted 😂 to the comment
        User otherUser = userRepository.save(new User("someone-else@example.com"));
        commentLikesRepository.save(new CommentLike(otherUser.getId(), testComment.getId(), Reaction.LAUGH));

        browserHelper.visit("/posts");
        assertThat(page.locator("#comment-reactions-" + testComment.getId())).containsText("😂 1");

        // the signed-in user also reacts 😂
        react("laugh");

        assertThat(page.locator("#comment-reactions-" + testComment.getId())).containsText("😂 2");
    }

    @Test
    public void testDifferentReactionsAreCountedSeparately() {
        User otherUser = userRepository.save(new User("someone-else@example.com"));
        commentLikesRepository.save(new CommentLike(otherUser.getId(), testComment.getId(), Reaction.DOLPHIN));

        browserHelper.visit("/posts");
        react("thumbs_up");

        Locator counts = page.locator("#comment-reactions-" + testComment.getId());
        assertThat(counts).containsText("👍 1");
        assertThat(counts).containsText("🐬 1");
    }
}