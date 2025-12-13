package com.rest.routes;

import com.rest.graphql.GraphQLProvider;
import graphql.schema.GraphQLSchema;
import graphql.schema.idl.*;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URISyntaxException;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;

@Path("/graphql")
@Produces(MediaType.APPLICATION_JSON)
public class GraphQLResource {

    private final GraphQLProvider provider;

    @Inject
    public GraphQLResource(GraphQLProvider provider) {
        this.provider = provider;
    }

    @GET
    @Path("/schema")
    @Produces(MediaType.TEXT_PLAIN)
    public Response getSchema() throws URISyntaxException {

        SchemaPrinter printer = new SchemaPrinter(
                SchemaPrinter.Options.defaultOptions()
                        .includeDirectives(true)
                        .includeSchemaDefinition(true)
        );
        GraphQLSchema schema = this.provider.getGraphQL().getGraphQLSchema();
        String sdl = printer.print(schema);
        return Response.ok(sdl).build();
    }
}
