package com.financebackend.financebackend.controller.auth;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // Step 1: values read from application.yaml (which reads your .env)
    @Value("${app.keycloak.base-url}")
    private String keycloakBaseUrl;
    @Value("${app.keycloak.realm}")
    private String realm;
    @Value("${app.keycloak.client-id}")
    private String clientId;
    @Value("${app.keycloak.backend-url}")
    private String backendUrl;
    @Value("${app.keycloak.client-secret}")
    private String clientSecret;
    @Value("${app.keycloak.frontend-url}")
    private String frontendUrl;
    @Value("${app.keycloak.frontend-home-path}")
    private String frontendHomePath;
    @Value("${app.keycloak.frontend-login-path}")
    private String frontendLoginPath;
    @Value("${app.keycloak.cookies.access-token}")
    private String accessCookieName;
    @Value("${app.keycloak.cookies.refresh-token}")
    private String refreshCookieName;
    @Value("${app.keycloak.cookies.id-token}")
    private String idCookieName;

    private final RestClient restClient = RestClient.create();

    @Value("${app.keycloak.cookie-secure}")
    private boolean cookieSecure;
    @Value("${app.keycloak.cookies.oauth-state}")
    private String stateCookieName;
    @Value("${app.keycloak.cookies.oauth-verifier}")
    private String verifierCookieName;

    @GetMapping("/login")
    public void login(@RequestParam(required = false) String provider,
                      HttpServletResponse res) throws IOException {

        // Step 2: create two random secrets.
        // state    -> proves, when Keycloak sends the user back, that WE started this login (anti-CSRF)
        // verifier -> PKCE secret; Keycloak only gives tokens to whoever knows it
        String state = randomString();
        String verifier = randomString();

        // Step 3: remember both in short-lived HttpOnly cookies. /callback will read them back.
        addCookie(res, stateCookieName, state);
        addCookie(res, verifierCookieName, verifier);

        // Step 4: build the Keycloak URL and redirect the browser to it.
        UriComponentsBuilder url = UriComponentsBuilder
                .fromUriString(keycloakBaseUrl + "/realms/" + realm + "/protocol/openid-connect/auth")
                .queryParam("client_id", clientId)
                .queryParam("response_type", "code")
                .queryParam("scope", "openid profile email")
                .queryParam("redirect_uri", backendUrl + "/api/auth/callback")
                .queryParam("state", state)
                .queryParam("code_challenge", sha256(verifier)) // we send the HASH, keep the verifier secret
                .queryParam("code_challenge_method", "S256");

        if (provider != null && provider.matches("[a-zA-Z0-9_-]{1,50}")) {
            url.queryParam("kc_idp_hint", provider); // "google" -> Keycloak skips its page, goes to Google
        }

        res.sendRedirect(url.build().encode().toUriString());
    }

    @GetMapping("/callback")
    public void callback(@RequestParam(required = false) String code,
                         @RequestParam(required = false) String state,
                         @RequestParam(required = false) String error,
                         // Step 1: read back the two cookies we created in /login
                         @CookieValue(name = "${app.keycloak.cookies.oauth-state}", required = false) String savedState,
                         @CookieValue(name = "${app.keycloak.cookies.oauth-verifier}", required = false) String verifier,
                         HttpServletResponse res) throws IOException {

        clearCookie(res, stateCookieName, "/api/auth");
        clearCookie(res, verifierCookieName, "/api/auth");

        if (error != null) {
            redirectToLogin(res, "access_denied");
            return;
        }
        if (code == null || savedState == null || verifier == null
                || !MessageDigest.isEqual(savedState.getBytes(StandardCharsets.UTF_8),
                                          state == null ? new byte[0] : state.getBytes(StandardCharsets.UTF_8))) {
            redirectToLogin(res, "invalid_state");
            return;
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("code", code);
        form.add("redirect_uri", backendUrl + "/api/auth/callback"); // must be identical to the one used in /login
        form.add("code_verifier", verifier);

        Map<?, ?> tokens;
        try {
            tokens = restClient.post()
                    .uri(keycloakBaseUrl + "/realms/" + realm + "/protocol/openid-connect/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(Map.class);
        } catch (RestClientException e) {
            redirectToLogin(res, "token_exchange_failed");
            return;
        }

        addTokenCookie(res, accessCookieName, (String) tokens.get("access_token"), seconds(tokens, "expires_in", 300), "/");
        addTokenCookie(res, refreshCookieName, (String) tokens.get("refresh_token"), seconds(tokens, "refresh_expires_in", 1800), "/api/auth");
        addTokenCookie(res, idCookieName, (String) tokens.get("id_token"), seconds(tokens, "refresh_expires_in", 1800), "/api/auth");

        res.sendRedirect(frontendUrl + frontendHomePath);
    }

    // ---- helpers ----

    private void redirectToLogin(HttpServletResponse res, String error) throws IOException {
        res.sendRedirect(frontendUrl + frontendLoginPath + "?error=" + error);
    }

    private static long seconds(Map<?, ?> tokens, String key, long fallback) {
        return tokens.get(key) instanceof Number n && n.longValue() > 0 ? n.longValue() : fallback;
    }

    private void addTokenCookie(HttpServletResponse res, String name, String value, long maxAgeSeconds, String path) {
        if (value == null) return;
        res.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(name, value)
                .httpOnly(true).secure(cookieSecure).sameSite("Lax")
                .path(path).maxAge(Duration.ofSeconds(maxAgeSeconds)).build().toString());
    }

    private void clearCookie(HttpServletResponse res, String name, String path) {
        res.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(name, "")
                .httpOnly(true).secure(cookieSecure).sameSite("Lax")
                .path(path).maxAge(Duration.ZERO).build().toString());
    }

    private void addCookie(HttpServletResponse res, String name, String value) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
                .httpOnly(true)               // JavaScript can't read it
                .secure(cookieSecure)         // true only on https
                .sameSite("Lax")              // must be Lax so it survives the redirect back from Keycloak
                .path("/api/auth")            // only sent to our auth endpoints
                .maxAge(Duration.ofMinutes(5))
                .build();
        res.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private static String randomString() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sha256(String value) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
