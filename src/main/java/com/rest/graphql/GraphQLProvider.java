package com.rest.graphql;

import graphql.GraphQL;
import graphql.schema.GraphQLSchema;

import graphql.schema.idl.RuntimeWiring;
import graphql.schema.idl.SchemaGenerator;
import graphql.schema.idl.SchemaParser;
import graphql.schema.idl.TypeDefinitionRegistry;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class GraphQLProvider {

    public GraphQLProvider() {}

    public List<File> findGraphqlSchemaFiles(String folderPath) throws URISyntaxException {
        List<File> graphqlFiles = new ArrayList<>();

        // 1. Get the URL for the folder from the classpath
        URL folderUrl = getClass().getClassLoader().getResource(folderPath);

        if (folderUrl == null) {
            System.err.println("Error: folder path not found in classpath: " + folderPath);
            return graphqlFiles;
        }

        // 2. Convert the URL to a File object
        Path path = Paths.get(folderUrl.toURI());
        if (Files.exists(path) && Files.isDirectory(path)) {
            try (Stream<Path> stream = Files.list(path)) {
                stream.forEach(p -> {
                    String filename = p.getFileName().toString();
                    if (!Files.isDirectory(p) && filename.endsWith(".graphql")) {
                        graphqlFiles.add(p.toFile());
                    }
                });
            } catch (IOException e) {
                System.err.println("Error listing directory: " + e.getMessage());
            }
        }
        return graphqlFiles;
    }

    public GraphQL getGraphQL() throws URISyntaxException {
        List<File> files = findGraphqlSchemaFiles("graphql");
        TypeDefinitionRegistry registry = new TypeDefinitionRegistry();
        SchemaParser schemaParser = new SchemaParser();

        for (File f:  files) {
            registry.merge(schemaParser.parse(f));
        }
        RuntimeWiring wiring = RuntimeWiring.newRuntimeWiring().build();
        GraphQLSchema schema = new SchemaGenerator().makeExecutableSchema(registry, wiring);
        return GraphQL.newGraphQL(schema).build();
    }
}
