package com.jeevan.smart_notes_api.security.oauth2;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OAuth2AuthenticationSuccessHandlerTest {

    private OAuthCodeService codeService;
    private OAuth2AuthenticationSuccessHandler handler;

    @BeforeEach
    void setUp() {
        codeService = mock(OAuthCodeService.class);

        handler = new OAuth2AuthenticationSuccessHandler(
                codeService,
                "https://frontend.example.com"
        );
    }

    private OAuth2AuthenticationToken createAuthentication(
            Map<String, Object> attributes
    ) {
        // DefaultOAuth2User requires a non-null name attribute.
        // Use a separate attribute so email can be missing in negative tests.
        Map<String, Object> userAttributes = new HashMap<>(attributes);

        userAttributes.putIfAbsent("id", 12345L);

        DefaultOAuth2User principal = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                userAttributes,
                "id"
        );

        return new OAuth2AuthenticationToken(
                principal,
                principal.getAuthorities(),
                "github"
        );
    }

    @Test
    void onAuthenticationSuccess_ShouldRedirectWithGeneratedCode()
            throws ServletException, IOException {

        Map<String, Object> attributes = new HashMap<>();
        attributes.put("email", "user@example.com");
        attributes.put("email_verified", true);

        OAuth2AuthenticationToken authentication =
                createAuthentication(attributes);

        when(codeService.createCode("user@example.com"))
                .thenReturn("generated-test-code");

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(
                request,
                response,
                authentication
        );

        assertEquals(
                "https://frontend.example.com/oauth/callback?code=generated-test-code",
                response.getRedirectedUrl()
        );

        verify(codeService).createCode("user@example.com");
    }

    @Test
    void onAuthenticationSuccess_ShouldRejectMissingEmail()
            throws ServletException, IOException {

        Map<String, Object> attributes = new HashMap<>();
        attributes.put("email_verified", true);

        OAuth2AuthenticationToken authentication =
                createAuthentication(attributes);

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(
                request,
                response,
                authentication
        );

        assertEquals(401, response.getStatus());

        verifyNoInteractions(codeService);
    }

    @Test
    void onAuthenticationSuccess_ShouldRejectUnverifiedEmail()
            throws ServletException, IOException {

        Map<String, Object> attributes = new HashMap<>();
        attributes.put("email", "user@example.com");
        attributes.put("email_verified", false);

        OAuth2AuthenticationToken authentication =
                createAuthentication(attributes);

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(
                request,
                response,
                authentication
        );

        assertEquals(401, response.getStatus());

        verifyNoInteractions(codeService);
    }

    @Test
    void onAuthenticationSuccess_ShouldRejectMissingVerificationFlag()
            throws ServletException, IOException {

        Map<String, Object> attributes = new HashMap<>();
        attributes.put("email", "user@example.com");

        OAuth2AuthenticationToken authentication =
                createAuthentication(attributes);

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(
                request,
                response,
                authentication
        );

        assertEquals(401, response.getStatus());

        verifyNoInteractions(codeService);
    }

    @Test
    void onAuthenticationSuccess_ShouldNotGenerateCodeForInvalidAuthentication()
            throws ServletException, IOException {

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(
                request,
                response,
                mock(org.springframework.security.core.Authentication.class)
        );

        assertEquals(401, response.getStatus());

        verifyNoInteractions(codeService);
    }
}