package com.rest.graphql;

import com.rest.graphql.resolvers.BookResolver;
import graphql.GraphQL;
import graphql.kickstart.tools.SchemaParserBuilder;
import graphql.schema.GraphQLSchema;
import graphql.kickstart.tools.SchemaParser;
import jakarta.inject.Inject;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class GraphQLProvider {
    static final String FOLDER_NAME = "graphql";
    private final BookResolver bookResolver;

    @Inject
    public GraphQLProvider(BookResolver bookResolver) {
        this.bookResolver = bookResolver;
    }

    public List<String> findGraphqlSchemaFiles() throws IOException, URISyntaxException {
        List<String> graphqlSchemaFilenames = new ArrayList<>();
        URL folderUrl = getClass().getClassLoader().getResource(FOLDER_NAME);

        if (folderUrl == null) {
            System.err.println("Error: folder path not found in classpath: " + FOLDER_NAME);
            return graphqlSchemaFilenames;
        }

        URI uri = folderUrl.toURI();

        // Check if we're running from JAR or filesystem
        if (uri.getScheme().equals("jar")) {
            // Running from JAR
            try (FileSystem fileSystem = FileSystems.newFileSystem(uri, Collections.emptyMap())) {
                Path path = fileSystem.getPath(FOLDER_NAME);
                try (Stream<Path> walk = Files.walk(path, 1)) {
                    walk.filter(p -> !Files.isDirectory(p))
                            .filter(p -> p.toString().endsWith(".graphql"))
                            .forEach(p -> {
                                    graphqlSchemaFilenames.add(p.getFileName().toString());
                            });
                }
            }
        } else {
            // Running from filesystem (development)
            Path path = Paths.get(uri);
            try (Stream<Path> walk = Files.walk(path, 1)) {
                walk.filter(p -> !Files.isDirectory(p))
                        .filter(p -> p.toString().endsWith(".graphql"))
                        .forEach(p -> {
                                graphqlSchemaFilenames.add(p.getFileName().toString());
                        });
            }
        }

        return graphqlSchemaFilenames;
    }

    public GraphQL getGraphQL() throws URISyntaxException, IOException {
        List<String> filesNames = findGraphqlSchemaFiles();
        SchemaParserBuilder builder = SchemaParser.newParser();
        builder.resolvers(bookResolver);
        // Parse each schema content
        for (String name : filesNames) {
            builder.files(FOLDER_NAME + "/" +  name);
        }

        GraphQLSchema schema = builder.build().makeExecutableSchema();
        return GraphQL.newGraphQL(schema).build();
    }
}
