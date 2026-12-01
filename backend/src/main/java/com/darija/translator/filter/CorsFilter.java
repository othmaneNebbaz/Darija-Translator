package com.darija.translator.filter;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

/**
 * Full CORS filter authorizing {@code OPTIONS} preflight and {@code POST} requests
 * from Chrome Extension origins ({@code chrome-extension://*}) and local development tools.
 */
@Provider
@PreMatching
@Priority(Priorities.HEADER_DECORATOR)
public class CorsFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final String ALLOWED_METHODS = "GET, POST, OPTIONS";
    private static final String ALLOWED_HEADERS = "Origin, Content-Type, Accept, Authorization";

    @Override
    public void filter(ContainerRequestContext requestContext) {
        if ("OPTIONS".equalsIgnoreCase(requestContext.getMethod())) {
            String origin = requestContext.getHeaderString("Origin");
            Response.ResponseBuilder builder = Response.ok();
            applyCorsHeaders(builder, origin);
            requestContext.abortWith(builder.build());
        }
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        String origin = requestContext.getHeaderString("Origin");
        MultivaluedMap<String, Object> headers = responseContext.getHeaders();
        String allowOrigin = resolveAllowedOrigin(origin);
        if (allowOrigin != null) {
            headers.putSingle("Access-Control-Allow-Origin", allowOrigin);
            headers.putSingle("Vary", "Origin");
            if (!"*".equals(allowOrigin)) {
                headers.putSingle("Access-Control-Allow-Credentials", "true");
            }
        }
        headers.putSingle("Access-Control-Allow-Methods", ALLOWED_METHODS);
        headers.putSingle("Access-Control-Allow-Headers", ALLOWED_HEADERS);
        headers.putSingle("Access-Control-Max-Age", "86400");
    }

    private void applyCorsHeaders(Response.ResponseBuilder builder, String origin) {
        String allowOrigin = resolveAllowedOrigin(origin);
        if (allowOrigin != null) {
            builder.header("Access-Control-Allow-Origin", allowOrigin);
            builder.header("Vary", "Origin");
            if (!"*".equals(allowOrigin)) {
                builder.header("Access-Control-Allow-Credentials", "true");
            }
        }
        builder.header("Access-Control-Allow-Methods", ALLOWED_METHODS);
        builder.header("Access-Control-Allow-Headers", ALLOWED_HEADERS);
        builder.header("Access-Control-Max-Age", "86400");
    }

    private String resolveAllowedOrigin(String origin) {
        if (origin == null || origin.isBlank()) {
            return "*";
        }
        if (origin.startsWith("chrome-extension://")
                || origin.startsWith("http://localhost")
                || origin.startsWith("http://127.0.0.1")) {
            return origin;
        }
        return null;
    }
}
