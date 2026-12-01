package com.darija.translator.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.authentication.mechanism.http.HttpAuthenticationMechanism;
import jakarta.security.enterprise.authentication.mechanism.http.HttpMessageContext;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStoreHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Jakarta Authentication {@link HttpAuthenticationMechanism} enforcing HTTP Basic Auth
 * while allowing CORS {@code OPTIONS} preflight requests to pass through.
 */
@ApplicationScoped
public class BasicAuthenticationMechanism implements HttpAuthenticationMechanism {

    private static final String BASIC_PREFIX = "Basic ";

    @Inject
    private IdentityStoreHandler identityStoreHandler;

    @Override
    public AuthenticationStatus validateRequest(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpMessageContext httpMessageContext) {

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return httpMessageContext.doNothing();
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith(BASIC_PREFIX)) {
            UsernamePasswordCredential credential = decodeBasicHeader(authHeader);
            if (credential != null) {
                CredentialValidationResult result = identityStoreHandler.validate(credential);
                if (result.getStatus() == CredentialValidationResult.Status.VALID) {
                    return httpMessageContext.notifyContainerAboutLogin(result);
                }
            }
            return sendUnauthorized(request, response);
        }

        if (httpMessageContext.isProtected()) {
            return sendUnauthorized(request, response);
        }

        return httpMessageContext.doNothing();
    }

    private UsernamePasswordCredential decodeBasicHeader(String authHeader) {
        try {
            String base64Credentials = authHeader.substring(BASIC_PREFIX.length()).trim();
            byte[] decodedBytes = Base64.getDecoder().decode(base64Credentials);
            String credentials = new String(decodedBytes, StandardCharsets.UTF_8);
            int separatorIndex = credentials.indexOf(':');
            if (separatorIndex <= 0) {
                return null;
            }
            String username = credentials.substring(0, separatorIndex);
            String password = credentials.substring(separatorIndex + 1);
            return new UsernamePasswordCredential(username, password);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private AuthenticationStatus sendUnauthorized(HttpServletRequest request, HttpServletResponse response) {
        String origin = request.getHeader("Origin");
        if (origin != null && (origin.startsWith("chrome-extension://")
                || origin.startsWith("http://localhost")
                || origin.startsWith("http://127.0.0.1"))) {
            response.setHeader("Access-Control-Allow-Origin", origin);
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setHeader("Vary", "Origin");
        }
        response.setHeader("WWW-Authenticate", "Basic realm=\"DarijaTranslator\"");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json; charset=UTF-8");
        try {
            response.getWriter().write(
                    "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Invalid or missing Basic Authentication credentials.\"}");
        } catch (IOException ignored) {
            // Response stream already closed.
        }
        return AuthenticationStatus.SEND_FAILURE;
    }
}
