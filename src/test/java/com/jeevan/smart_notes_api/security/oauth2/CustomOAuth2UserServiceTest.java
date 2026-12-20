
package com.jeevan.smart_notes_api.security.oauth2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class CustomOAuth2UserServiceTest {

    private MockRestServiceServer mockServer;
    private TestableCustomOAuth2UserService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();

        mockServer = MockRestServiceServer.bindTo(builder).build();

        service = new TestableCustomOAuth2UserService(builder);
    }

    private OAuth2UserRequest createRequest(String registrationId) {

        ClientRegistration registration =
                ClientRegistration.withRegistrationId(registrationId)
                        .clientId("test-client")
                        .clientSecret("test-secret")
                        .clientName("Test Provider")
                        .authorizationGrantType(
                                AuthorizationGrantType.AUTHORIZATION_CODE
                        )
                        .redirectUri("https://client.example.com/callback")
                        .authorizationUri(
                                "https://provider.example.com/oauth/authorize"
                        )
                        .tokenUri("https://provider.example.com/oauth/token")
                        .userInfoUri("https://provider.example.com/userinfo")
                        .userNameAttributeName("id")
                        .scope("read:user")
                        .build();

       OAuth2AccessToken accessToken = new OAuth2AccessToken(
                OAuth2AccessToken.TokenType.BEARER,
                "test-access-token",
                Instant.now(),
                Instant.now().plusSeconds(3600)
        );

        return new OAuth2UserRequest(registration, accessToken);
    }

    private OAuth2User createProviderUser() {
        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of(
                        "id", 12345,
                        "login", "testuser"
                ),
                "id"
        );
    }

    @Test
    void loadUser_ShouldReturnUserWithVerifiedPrimaryGitHubEmail() {

        mockServer.expect(requestTo(
                        "https://api.github.com/user/emails"
                ))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(
                        "Authorization",
                        "Bearer test-access-token"
                ))
                .andRespond(withSuccess(
                        """
                        [
                          {
                            "email": "user@example.com",
                            "primary": true,
                            "verified": true
                          }
                        ]
                        """,
                        MediaType.APPLICATION_JSON
                ));

        OAuth2User result = service.loadUser(createRequest("github"));

        assertEquals("user@example.com", result.getAttribute("email"));
        assertEquals(true, result.getAttribute("email_verified"));
        assertEquals("testuser", result.getAttribute("name"));
        assertEquals(
                12345,
                ((Number) result.getAttribute("id")).intValue()
        );

        mockServer.verify();
    }

    @Test
    void loadUser_ShouldRejectUnverifiedGitHubEmail() {

        mockServer.expect(requestTo(
                        "https://api.github.com/user/emails"
                ))
                .andRespond(withSuccess(
                        """
                        [
                          {
                            "email": "user@example.com",
                            "primary": true,
                            "verified": false
                          }
                        ]
                        """,
                        MediaType.APPLICATION_JSON
                ));

        OAuth2AuthenticationException exception = assertThrows(
                OAuth2AuthenticationException.class,
                () -> service.loadUser(createRequest("github"))
        );

        assertEquals(
                "oauth2_login_error",
                exception.getError().getErrorCode()
        );

        assertEquals(
                "A verified primary GitHub email is required",
                exception.getMessage()
        );

        mockServer.verify();
    }

    @Test
    void loadUser_ShouldRejectNonPrimaryVerifiedEmail() {

        mockServer.expect(requestTo(
                        "https://api.github.com/user/emails"
                ))
                .andRespond(withSuccess(
                        """
                        [
                          {
                            "email": "user@example.com",
                            "primary": false,
                            "verified": true
                          }
                        ]
                        """,
                        MediaType.APPLICATION_JSON
                ));

        OAuth2AuthenticationException exception = assertThrows(
                OAuth2AuthenticationException.class,
                () -> service.loadUser(createRequest("github"))
        );

        assertEquals(
                "A verified primary GitHub email is required",
                exception.getMessage()
        );

        mockServer.verify();
    }

    @Test
    void loadUser_ShouldRejectNullGitHubEmailResponse() {

        mockServer.expect(requestTo(
                        "https://api.github.com/user/emails"
                ))
                .andRespond(withSuccess(
                        "",
                        MediaType.APPLICATION_JSON
                ));

        OAuth2AuthenticationException exception = assertThrows(
                OAuth2AuthenticationException.class,
                () -> service.loadUser(createRequest("github"))
        );

        assertEquals(
                "GitHub did not return email information",
                exception.getMessage()
        );

        mockServer.verify();
    }

    @Test
    void loadUser_ShouldHandleGitHubApiException() {

        mockServer.expect(requestTo(
                        "https://api.github.com/user/emails"
                ))
                .andRespond(withServerError());

        OAuth2AuthenticationException exception = assertThrows(
                OAuth2AuthenticationException.class,
                () -> service.loadUser(createRequest("github"))
        );

        assertEquals(
                "Unable to retrieve GitHub email",
                exception.getMessage()
        );

        mockServer.verify();
    }

    @Test
    void loadUser_ShouldUseLoginWhenNameIsMissing() {

        service.setProviderUser(new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of(
                        "id", 12345,
                        "login", "githubuser"
                ),
                "id"
        ));

        mockServer.expect(requestTo(
                        "https://api.github.com/user/emails"
                ))
                .andRespond(withSuccess(
                        """
                        [
                          {
                            "email": "verified@example.com",
                            "primary": true,
                            "verified": true
                          }
                        ]
                        """,
                        MediaType.APPLICATION_JSON
                ));

        OAuth2User result = service.loadUser(createRequest("github"));

        assertEquals("githubuser", result.getAttribute("name"));
        assertEquals(
                "verified@example.com",
                result.getAttribute("email")
        );

        mockServer.verify();
    }

    @Test
    void loadUser_ShouldUseEmailWhenNameAndLoginAreMissing() {

        service.setProviderUser(new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of("id", 12345),
                "id"
        ));

        mockServer.expect(requestTo(
                        "https://api.github.com/user/emails"
                ))
                .andRespond(withSuccess(
                        """
                        [
                          {
                            "email": "verified@example.com",
                            "primary": true,
                            "verified": true
                          }
                        ]
                        """,
                        MediaType.APPLICATION_JSON
                ));

        OAuth2User result = service.loadUser(createRequest("github"));

        assertEquals(
                "verified@example.com",
                result.getAttribute("name")
        );

        mockServer.verify();
    }

    @Test
    void loadUser_ShouldReturnUserUnchangedForNonGitHubProvider() {

        OAuth2User providerUser = createProviderUser();

        service.setProviderUser(providerUser);

        OAuth2User result = service.loadUser(createRequest("google"));

        assertSame(providerUser, result);

        mockServer.verify();
    }

    private static class TestableCustomOAuth2UserService
            extends CustomOAuth2UserService {

        private OAuth2User providerUser;

        TestableCustomOAuth2UserService(RestClient.Builder builder) {
            super(builder);
            this.providerUser = createDefaultProviderUser();
        }

        @Override
        protected OAuth2User loadProviderUser(OAuth2UserRequest request) {
            return providerUser;
        }

        void setProviderUser(OAuth2User providerUser) {
            this.providerUser = providerUser;
        }

        private static OAuth2User createDefaultProviderUser() {
            return new DefaultOAuth2User(
                    List.of(new SimpleGrantedAuthority("ROLE_USER")),
                    Map.of(
                            "id", 12345,
                            "login", "testuser"
                    ),
                    "id"
            );
        }
    }
}
