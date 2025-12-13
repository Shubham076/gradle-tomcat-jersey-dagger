package com.rest.filters;

import com.rest.logger.AppLogger;
import com.rest.logger.Message;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.function.Consumer;

@Provider
public class RequestLogger implements ContainerRequestFilter, ContainerResponseFilter {

    @Inject
    public RequestLogger() {}
    private final AppLogger log = new AppLogger(RequestLogger.class);

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        long startTime = System.currentTimeMillis();
        requestContext.setProperty("startTime", startTime);
    }


    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        // Skip logging for health check endpoint
        String path = requestContext.getUriInfo().getPath();
        if (path.startsWith("health") || path.startsWith("/health")) {
            return;
        }
        Object startTime = requestContext.getProperty("startTime");
        long endTime = System.currentTimeMillis();
        String method = requestContext.getMethod();
        int status = responseContext.getStatus();
        Consumer<Message> message = (m) -> {
            m.withEvent("request completed")
                    .withKey("method", method)
                    .withKey("path", path)
                    .withKey("status", status);

            if (startTime != null) {
                long elapsed = endTime - (long) startTime;
                m.withKey("duration_ms", elapsed);
            }
        };
        log.info(message);
    }
}