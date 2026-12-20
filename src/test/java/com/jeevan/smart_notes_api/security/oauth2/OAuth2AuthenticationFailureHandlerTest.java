package com.jeevan.smart_notes_api.security.oauth2;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class OAuth2AuthenticationFailureHandlerTest {

    @Test
    void onAuthenticationFailure_ShouldRedirectToFrontendCallback()
            throws ServletException, IOException {

        String frontendOrigin = "https://example.com";

        OAuth2AuthenticationFailureHandler handler =
                new OAuth2AuthenticationFailureHandler(frontendOrigin);

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationFailure(
                request,
                response,
                new BadCredentialsException("Invalid credentials")
        );

        assertEquals(
                "https://example.com/oauth/callback?error=oauth_login_failed",
                response.getRedirectedUrl()
        );
    }

    @Test
    void onAuthenticationFailure_ShouldNotExposeExceptionMessage()
            throws ServletException, IOException {

        OAuth2AuthenticationFailureHandler handler =
                new OAuth2AuthenticationFailureHandler("https://example.com");

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationFailure(
                request,
                response,
                new BadCredentialsException("Sensitive authentication details")
        );

        assertFalse(response.getRedirectedUrl().contains(
                "Sensitive authentication details"
        ));
    }

    @Test
    void onAuthenticationFailure_ShouldUseConfiguredFrontendOrigin()
            throws ServletException, IOException {

        OAuth2AuthenticationFailureHandler handler =
                new OAuth2AuthenticationFailureHandler("https://frontend.example.org");

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationFailure(
                request,
                response,
                new BadCredentialsException("Authentication failed")
        );

        assertTrue(response.getRedirectedUrl().startsWith(
                "https://frontend.example.org/oauth/callback"
        ));
    }
}