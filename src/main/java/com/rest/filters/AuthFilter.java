package com.rest.filters;

import com.rest.config.AppConfig;
import com.rest.models.response.ErrorResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;


/**
 * Authentication filter that checks for Authorization header
 * This acts as middleware for all API requests
 */
@Provider
public class AuthFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final AppConfig config;

    @Inject
    public AuthFilter(AppConfig config) {
        this.config = config;
    }

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String path = requestContext.getUriInfo().getPath();

        if (config != null && config.auth != null && !config.auth.enabled) {
            return;
        }

        // Skip auth for health check endpoint
        if (path.startsWith("health") || path.startsWith("/health")) {
            return;
        }

        // Get Authorization header
        String authHeader = requestContext.getHeaderString(AUTHORIZATION_HEADER);

        // Check if header exists
        if (authHeader == null || authHeader.isEmpty()) {
            abortWithUnauthorized(requestContext, "Missing Authorization header");
            return;
        }

        // Check if it's a Bearer token
        if (!authHeader.startsWith(BEARER_PREFIX)) {
            abortWithUnauthorized(requestContext, "invalid authorization header format. use: 'Bearer <token>'");
            return;
        }

        // Extract token
        String token = authHeader.substring(BEARER_PREFIX.length()).trim();

        // Validate token (simple check - in production use JWT validation)
        if (!isValidToken(token)) {
            abortWithUnauthorized(requestContext, "invalid or expired token");
            return;
        }

        // Token is valid, request proceeds
        System.out.println("✅ Request authorized with token: " + token);
    }

    private boolean isValidToken(String token) {
        // Simple validation - in production, validate JWT token
        // For demo: accept any token that's not empty and at least 10 chars
        int min = config.auth.tokenMinLength;;
        return token != null && token.length() >= min;
    }

    private void abortWithUnauthorized(ContainerRequestContext requestContext, String message) {
        Response.Status status = Response.Status.UNAUTHORIZED;
        ErrorResponse error = new ErrorResponse(status.getStatusCode(), status.getReasonPhrase(), message);
        requestContext.abortWith(
                Response.status(status)
                        .entity(error)
                        .build()
        );
    }

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) {}
}