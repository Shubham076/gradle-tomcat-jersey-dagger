package com.rest.routes;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rest.logger.AppLogger;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Custom error handler that returns JSON instead of HTML error pages
 */
public class ErrorResource extends HttpServlet {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    final AppLogger logger = new AppLogger(ErrorResource.class);

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        request.getPathInfo();
        // Get error details from request attributes
        Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
        String message = (String) request.getAttribute("jakarta.servlet.error.message");
        Throwable throwable = (Throwable) request.getAttribute("jakarta.servlet.error.exception");
        String requestUri = (String) request.getAttribute("jakarta.servlet.error.request_uri");
        logger.info(m -> m.withEvent("exception caught")
                .withThrowable(throwable)
        );
        // Default values
        if (statusCode == null) {
            statusCode = 500;
        }
        if (message == null || message.isEmpty()) {
            message = getDefaultMessage(statusCode);
        }
        if (requestUri == null) {
            requestUri = "unknown";
        }

        // Create error response
        ErrorResponse errorResponse = new ErrorResponse(
                statusCode,
                message,
                requestUri,
                throwable != null ? throwable.getClass().getSimpleName() : null
        );

        // Set response
        response.setStatus(statusCode);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // Write JSON response
        PrintWriter writer = response.getWriter();
        objectMapper.writeValue(writer, errorResponse);
        writer.flush();
    }

    private String getDefaultMessage(int statusCode) {
        return switch (statusCode) {
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 405 -> "Method Not Allowed";
            case 500 -> "Internal Server Error";
            case 502 -> "Bad Gateway";
            case 503 -> "Service Unavailable";
            default -> "Error";
        };
    }

    // Error response structure
    public static class ErrorResponse {
        public int status;
        public String error;
        public String message;
        public String path;
        public String exception;
        public long timestamp;

        public ErrorResponse(int status, String message, String path, String exception) {
            this.status = status;
            this.error = getDefaultMessage(status);
            this.message = message;
            this.path = path;
            this.exception = exception;
            this.timestamp = System.currentTimeMillis();
        }

        private String getDefaultMessage(int statusCode) {
            return switch (statusCode) {
                case 400 -> "Bad Request";
                case 401 -> "Unauthorized";
                case 403 -> "Forbidden";
                case 404 -> "Not Found";
                case 405 -> "Method Not Allowed";
                case 500 -> "Internal Server Error";
                case 502 -> "Bad Gateway";
                case 503 -> "Service Unavailable";
                default -> "Error";
            };
        }
    }
}