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

        @Test
        public void MyProfileLinkGoesToMyProfilePage() {
            browserHelper.visit("/posts");
            page.locator("#navbar a", new Page.LocatorOptions().setHasText("My Profile")).click();
            assertThat(page).hasURL(browserHelper.url("/myprofile"));
        }

        @Test
        public void HighContrastModeCanBeToggledAndPersistsAfterReload() {
            browserHelper.visit("/posts");

            assertThat(page.locator("#contrast-toggle img")).hasAttribute("src", "/images/high-con-1.png");
            assertThat(page.locator("#contrast-toggle-label")).hasText("High contrast: off");
            assertThat(page.locator("#contrast-toggle")).hasCSS("font-size", "12.8px");

            page.locator("#contrast-toggle").click();
            assertThat(page.locator("#contrast-toggle-label")).hasText("High contrast: on");
            assertThat(page.locator("#contrast-toggle img")).hasAttribute("src", "/images/high-con-2.png");
            assertThat(page.locator("#contrast-toggle")).hasAttribute("aria-pressed", "true");
            assertThat(page.locator("body")).hasClass("high-contrast");
            assertThat(page.locator("body")).hasCSS("background-color", "rgb(0, 0, 0)");
            assertThat(page.locator("#navbar a").first()).hasCSS("color", "rgb(255, 255, 0)");

            page.reload();
            assertThat(page.locator("#contrast-toggle")).hasAttribute("aria-pressed", "true");
            assertThat(page.locator("#contrast-toggle img")).hasAttribute("src", "/images/high-con-2.png");
            assertThat(page.locator("body")).hasClass("high-contrast");

            page.locator("#contrast-toggle").click();
            assertThat(page.locator("#contrast-toggle")).hasAttribute("aria-pressed", "false");
            assertThat(page.locator("#contrast-toggle img")).hasAttribute("src", "/images/high-con-1.png");
        }
    }