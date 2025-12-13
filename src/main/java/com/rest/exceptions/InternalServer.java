package com.rest.exceptions;

import com.rest.logger.AppLogger;
import com.rest.routes.ErrorResource;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import com.rest.models.response.ErrorResponse;

@Provider
public class InternalServer implements ExceptionMapper<Throwable> {
    final AppLogger logger = new AppLogger(InternalServer.class);

    @Override
    public Response toResponse(Throwable exception) {
        ErrorResponse err = new ErrorResponse(
                500,
                "Internal Server Error",
                exception.getMessage() != null
                        ? exception.getMessage()
                        : "An unexpected error occurred"
        );
        logger.info(m -> m.withEvent("exception caught")
                .withThrowable(exception)
        );
        return Response
                .status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(err)
                .build();
    }
}
