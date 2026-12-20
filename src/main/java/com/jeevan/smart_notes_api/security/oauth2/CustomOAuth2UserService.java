
package com.jeevan.smart_notes_api.security.oauth2;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final RestClient restClient;

    public CustomOAuth2UserService(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://api.github.com")
                .defaultHeader(
                        HttpHeaders.ACCEPT,
                        "application/vnd.github+json"
                )
                .build();
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request)
            throws OAuth2AuthenticationException {

        OAuth2User user = loadProviderUser(request);

        String registrationId = request.getClientRegistration()
                .getRegistrationId();

        if (!"github".equals(registrationId)) {
            return user;
        }

        String accessToken = request.getAccessToken().getTokenValue();

        List<Map<String, Object>> emails;

        try {
            emails = restClient.get()
                    .uri("/user/emails")
                    .headers(headers ->
                            headers.setBearerAuth(accessToken)
                    )
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

        } catch (Exception exception) {
            throw oauthError(
                    "Unable to retrieve GitHub email"
            );
        }

        if (emails == null) {
            throw oauthError("GitHub did not return email information");
        }

        String verifiedEmail = emails.stream()
                .filter(item ->
                        Boolean.TRUE.equals(item.get("primary"))
                                && Boolean.TRUE.equals(item.get("verified"))
                )
                .map(item -> (String) item.get("email"))
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow(() ->
                        oauthError(
                                "A verified primary GitHub email is required"
                        )
                );

        Map<String, Object> attributes =
                new HashMap<>(user.getAttributes());

        attributes.put("email", verifiedEmail);
        attributes.put("email_verified", true);

        if (attributes.get("name") == null) {
            attributes.put(
                    "name",
                    attributes.getOrDefault("login", verifiedEmail)
            );
        }

        Collection<GrantedAuthority> authorities =
                new ArrayList<>(user.getAuthorities());

        return new DefaultOAuth2User(
                authorities,
                attributes,
                "id"
        );
    }

    protected OAuth2User loadProviderUser(OAuth2UserRequest request) {
        return super.loadUser(request);
    }

    private OAuth2AuthenticationException oauthError(String message) {
        return new OAuth2AuthenticationException(
                new OAuth2Error("oauth2_login_error"),
                message
        );
    }
}
