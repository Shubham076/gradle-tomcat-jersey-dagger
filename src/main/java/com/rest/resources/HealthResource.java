package com.rest.resources;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/health")
@Produces(MediaType.APPLICATION_JSON)
public class HealthResource {

    @GET
    public Response health() {
        HealthResponse response = new HealthResponse(
                "healthy",
                "Service is running with virtual threads",
                System.currentTimeMillis()
        );
        return Response.ok(response).build();
    }

    public static class HealthResponse {
        public String status;
        public String message;
        public long timestamp;

        public HealthResponse(String status, String message, long timestamp) {
            this.status = status;
            this.message = message;
            this.timestamp = timestamp;
        }
    }
}