package com.rest.routes;

import com.rest.graphql.GraphQLProvider;
import graphql.ExecutionInput;
import graphql.ExecutionResult;
import graphql.GraphQL;
import graphql.schema.GraphQLSchema;
import graphql.schema.idl.*;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.Map;

@Path("/graphql")
@Produces(MediaType.APPLICATION_JSON)
public class GraphQLRoute {

    private final GraphQLSchema schema;
    private final GraphQL graphQL;

    @Inject
    public GraphQLRoute(GraphQLProvider provider) {
        try {
            this.graphQL = provider.getGraphQL();
            this.schema = graphQL.getGraphQLSchema();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @GET
    @Path("/schema")
    @Produces(MediaType.TEXT_PLAIN)
    public Response getSchema() throws URISyntaxException, IOException {

        SchemaPrinter printer = new SchemaPrinter(
                SchemaPrinter.Options.defaultOptions()
                        .includeDirectives(true)
                        .includeSchemaDefinition(true)
        );
        String sdl = printer.print(this.schema);
        return Response.ok(sdl).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response execute(Map<String, Object> request) {
        // Validate request
        ValidationResult validation = validateRequest(request);
        if (!validation.isValid()) {
            return createErrorResponse(Response.Status.BAD_REQUEST, validation.getError());
        }

        try {
            String query = (String) request.get("query");
            Map<String, Object> variables = extractVariables(request);

            ExecutionInput input = ExecutionInput.newExecutionInput()
                    .query(query)
                    .variables(variables)
                    .build();

            ExecutionResult result = graphQL.execute(input);
            return Response.ok(result.toSpecification()).build();

        } catch (IllegalArgumentException e) {
            return createErrorResponse(Response.Status.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            return createErrorResponse(
                    Response.Status.INTERNAL_SERVER_ERROR,
                    "Error executing GraphQL query: " + e.getMessage()
            );
        }
    }

    private ValidationResult validateRequest(Map<String, Object> request) {
        if (request == null) {
            return ValidationResult.invalid("request body cannot be empty");
        }

        String query = (String) request.get("query");
        if (query == null || query.trim().isEmpty()) {
            return ValidationResult.invalid("query cannot be empty");
        }

        return ValidationResult.valid();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> extractVariables(Map<String, Object> request) {
        Object variablesObj = request.get("variables");

        if (variablesObj == null) {
            return Collections.emptyMap();
        }

        if (!(variablesObj instanceof Map)) {
            throw new IllegalArgumentException("variables must be a json object");
        }

        return (Map<String, Object>) variablesObj;
    }

    private Response createErrorResponse(Response.Status status, String message) {
        return Response.status(status)
                .entity(Map.of("error", message))
                .build();
    }

    // Simple validation result class
    private static class ValidationResult {
        private final boolean valid;
        private final String error;

        private ValidationResult(boolean valid, String error) {
            this.valid = valid;
            this.error = error;
        }

        static ValidationResult valid() {
            return new ValidationResult(true, null);
        }

        static ValidationResult invalid(String error) {
            return new ValidationResult(false, error);
        }

        boolean isValid() {
            return valid;
        }

        String getError() {
            return error;
        }
    }
}
