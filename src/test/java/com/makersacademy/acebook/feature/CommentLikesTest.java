package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Comment;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.*;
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
public class CommentLikesTest {
    @LocalServerPort int port;

    @Autowired UserRepository userRepository;
    @Autowired PostRepository postRepository;
    @Autowired CommentRepository commentRepository;
    @Autowired CommentLikesRepository commentLikesRepository;

    BrowserHelper browserHelper;
    Page page;
    Comment testComment;

    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();

        User testUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        userRepository.save(testUser);

        Post post = new Post();
        post.setUser(testUser);
        post.setTitle("Comment likes test");
        post.setContent("A post with a comment");
        postRepository.save(post);

        testComment = commentRepository.save(new Comment("Nice post!", post, testUser));
    }

    @AfterEach
    public void tearDown() {
        commentLikesRepository.deleteAll();
        commentRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();
        browserHelper.close();
    }

    @Test
    public void userCanLikeAComment() {
        browserHelper.visit("/posts");
        page.locator("#like-comment-" + testComment.getId()).click();

        assertThat(page.locator("#like-comment-" + testComment.getId())).hasText("Liked");
        assertThat(page.locator("#comment-like-count-" + testComment.getId())).hasText("❤️ 1");
        assertEquals(1, commentLikesRepository.countByCommentId(testComment.getId()));
    }

    @Test
    public void userCanUnlikeAComment() {
        browserHelper.visit("/posts");
        page.locator("#like-comment-" + testComment.getId()).click();
        assertThat(page.locator("#like-comment-" + testComment.getId())).hasText("Liked");   // wait for the reload

        page.locator("#like-comment-" + testComment.getId()).click();
        assertThat(page.locator("#like-comment-" + testComment.getId())).hasText("Like");
        assertThat(page.locator("#comment-like-count-" + testComment.getId())).hasCount(0);  // count hidden at 0
        assertEquals(0, commentLikesRepository.countByCommentId(testComment.getId()));
    }
}