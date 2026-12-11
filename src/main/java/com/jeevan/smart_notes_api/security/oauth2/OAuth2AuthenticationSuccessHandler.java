
package com.jeevan.smart_notes_api.security.oauth2;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Map;

@Component
public class OAuth2AuthenticationSuccessHandler
        implements AuthenticationSuccessHandler {

    private final OAuthCodeService codeService;
    private final String frontendOrigin;

    public OAuth2AuthenticationSuccessHandler(
            OAuthCodeService codeService,
            @Value("${app.cors.allowed-origin}") String frontendOrigin) {
        this.codeService = codeService;
        this.frontendOrigin = frontendOrigin;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        if (!(authentication instanceof OAuth2AuthenticationToken token)) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Unsupported OAuth authentication"
            );
            return;
        }

        OAuth2User principal = token.getPrincipal();
        Map<String, Object> attributes = principal.getAttributes();

        String email = principal.getAttribute("email");
        Object verified = attributes.get("email_verified");

        if (principal instanceof OidcUser oidcUser) {
            email = oidcUser.getEmail();
            verified = oidcUser.getClaim("email_verified");
        }

        if (email == null || !Boolean.TRUE.equals(verified)) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "A verified provider email is required"
            );
            return;
        }

        String code = codeService.createCode(email);

        String redirectUrl = UriComponentsBuilder
                .fromUriString(frontendOrigin + "/oauth/callback")
                .queryParam("code", code)
                .build()
                .encode()
                .toUriString();

        response.sendRedirect(redirectUrl);
    }
}
