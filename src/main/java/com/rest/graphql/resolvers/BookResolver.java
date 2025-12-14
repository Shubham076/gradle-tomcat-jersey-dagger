package com.rest.graphql.resolvers;

import com.rest.models.graphql.types.Book;

import graphql.kickstart.tools.GraphQLQueryResolver;

public class BookResolver implements GraphQLQueryResolver {

    public Book getBook(String id) {
        return new Book(id, "Book " + id);
    }
}
