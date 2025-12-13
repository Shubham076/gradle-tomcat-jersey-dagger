package com.rest.exceptions;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import com.rest.models.response.ErrorResponse;

@Provider
public class InternalServer implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable exception) {
        ErrorResponse err = new ErrorResponse(
                500,
                "Internal Server Error",
                exception.getMessage() != null
                        ? exception.getMessage()
                        : "An unexpected error occurred"
        );

        return Response
                .status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(err)
                .build();
    }
}
