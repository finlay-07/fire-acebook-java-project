package com.makersacademy.acebook.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Checks the real SecurityConfiguration (the feature tests replace it with TestSecurityConfiguration).
// A made-up Zitadel client stands in for the real one, so this test doesn't need the internet.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("security-integration")
public class AnonymousAccessTest {

    @TestConfiguration
    static class FakeZitadelClient {
        @Bean
        ClientRegistrationRepository clientRegistrationRepository() {
            ClientRegistration zitadel = ClientRegistration.withRegistrationId("zitadel")
                    .clientId("test-client-id")
                    .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                    .scope("openid", "profile", "email")
                    .authorizationUri("https://example.com/oauth/authorize")
                    .tokenUri("https://example.com/oauth/token")
                    .userInfoUri("https://example.com/userinfo")
                    .jwkSetUri("https://example.com/jwks")
                    .userNameAttributeName("sub")
                    .build();
            return new InMemoryClientRegistrationRepository(zitadel);
        }
    }

    @Autowired
    MockMvc mockMvc;

    @Test
    void anonymousUserIsSentToZitadelToSignIn() throws Exception {
        mockMvc.perform(get("/posts"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/oauth2/authorization/zitadel"));
    }
}
