package com.makersacademy.acebook.feature;


import com.makersacademy.acebook.config.TestSecurityConfiguration;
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

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SavePostsTest {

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


    @Autowired
    public SavesRepository savesRepository;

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


    @Test
    public void testPostSavedToDatabase() {
        browserHelper.visit("/posts");
        page.locator(".like-form .save-button").first().click();
        boolean hasData = savesRepository.count() > 0;
        assertTrue(hasData);

    }

    @Test
    public void testPostUnSavedNotInDatabase() {
        browserHelper.visit("/posts");
        page.locator(".like-form .save-button").first().click();
        page.locator(".like-form .unsave-button").first().click();
        boolean hasData = savesRepository.count() > 0;
        assertFalse(hasData);


    }

    @Test
    public void testMultiplePostsSavedToDatabase() {
        browserHelper.visit("/posts");
        page.locator(".like-form .save-button").first().click();
        page.locator(".like-form .save-button").last().click();
        boolean hasData = savesRepository.count() > 1;
        assertTrue(hasData);


    }




    @Test
    public void testMultiplePostUnSavedNotInDatabase() {
        browserHelper.visit("/posts");
        page.locator(".like-form .save-button").first().click();
        page.locator(".like-form .save-button").first().click();
        page.locator(".like-form .unsave-button").first().click();
        page.locator(".like-form .unsave-button").first().click();
        boolean hasData = savesRepository.count() > 0;
        assertFalse(hasData);


    }
}

