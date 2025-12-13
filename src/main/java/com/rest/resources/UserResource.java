package com.rest.resources;

import com.rest.models.User;
import com.rest.services.UserService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import jakarta.inject.Inject;

@Path("/api/v1/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {
    private final UserService userService;

    @Inject
    public UserResource(UserService userService) {
        this.userService = userService;
    }

    /**
     * GET /api/v1/users - Get all users
     */
    @GET
    public Response getAllUsers() {
        return Response.ok(userService.getAllUsers()).build();
    }

    /**
     * GET /api/v1/users/{id} - Get user by ID
     */
    @GET
    @Path("/{id}")
    public Response getUserById(@PathParam("id") Long id) {
        return userService.getUserById(id)
                .map(user -> Response.ok(user).build())
                .orElse(Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorResponse("User not found"))
                        .build());
    }

    /**
     * POST /api/v1/users - Create a new user
     */
    @POST
    public Response createUser(CreateUserRequest request) {
        if (request.username == null || request.email == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Username and email are required"))
                    .build();
        }

        User user = userService.createUser(request.username, request.email);
        return Response.status(Response.Status.CREATED).entity(user).build();
    }

    /**
     * PUT /api/v1/users/{id} - Update user
     */
    @PUT
    @Path("/{id}")
    public Response updateUser(@PathParam("id") Long id, UpdateUserRequest request) {
        return userService.updateUser(id, request.username, request.email)
                .map(user -> Response.ok(user).build())
                .orElse(Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorResponse("User not found"))
                        .build());
    }

    /**
     * DELETE /api/v1/users/{id} - Delete user
     */
    @DELETE
    @Path("/{id}")
    public Response deleteUser(@PathParam("id") Long id) {
        boolean deleted = userService.deleteUser(id);
        if (deleted) {
            return Response.ok(new SuccessResponse("User deleted successfully")).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse("User not found"))
                    .build();
        }
    }

    // DTOs
    public static class CreateUserRequest {
        public String username;
        public String email;
    }

    public static class UpdateUserRequest {
        public String username;
        public String email;
    }

    public static class ErrorResponse {
        public String error;

        public ErrorResponse(String error) {
            this.error = error;
        }
    }

    public static class SuccessResponse {
        public String message;

        public SuccessResponse(String message) {
            this.message = message;
        }
    }
}