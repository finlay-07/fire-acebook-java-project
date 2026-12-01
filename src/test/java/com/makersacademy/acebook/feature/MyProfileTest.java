package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.config.TestSecurityConfiguration;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.CommentRepository;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import net.datafaker.Faker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class MyProfileTest {
    @LocalServerPort
    int port;

    @Autowired
    public UserRepository userRepository;

    @Autowired
    public PostRepository postRepository;

    @Autowired
    public CommentRepository commentRepository;

    BrowserHelper browserHelper;
    Page page;
    Faker faker;
    Post testPost;
    User testUser;

    @BeforeEach
    public void setup() {
        browserHelper = new BrowserHelper(port);
        page = browserHelper.page();
        faker = new Faker();

        //Saving a test user that we will use throughout the tests
        //The test user is always signed in (see TestSecurityConfiguration), so their email must match
        testUser = new User(TestSecurityConfiguration.TEST_USER_EMAIL);
        testUser.setAvatarUrl("/images/default-avatar.png");
        userRepository.save(testUser);


        //Creating a post linked to this test user
        testPost = new Post();
        testPost.setUser(testUser);
        testPost.setContent("This is a test post");
        postRepository.save(testPost);
    }

    //This block will run after each test
    @AfterEach
    public void tearDown() {
        //Clean up the test data after each test
        commentRepository.deleteAll();
        postRepository.deleteAll();
        userRepository.deleteAll();

        browserHelper.close();
    }

    @Test
    public void testUserCanViewMyProfilePage() {
        browserHelper.visit("/myprofile");

        assertThat(page.locator("body")).containsText(testUser.getUsername());
        assertThat(page.locator("#profile-avatar")).hasAttribute("src", "/images/default-avatar.png");
    }

    @Test
    public void testUserCanUploadProfilePhoto() throws IOException {
        Path tempImage = Files.createTempFile("avatar", ".png");
        Files.write(tempImage, new byte[]{1, 2, 3});

        browserHelper.visit("/myprofile");
        page.setInputFiles("input[name='avatarFile']", tempImage);
        page.locator("form[action='/myprofile'] button[type='submit']").click();

        assertThat(page.locator("#profile-avatar")).not().hasAttribute("src", "/images/default-avatar.png");
        Files.deleteIfExists(tempImage);
    }




}
