package com.rest.di;

import com.rest.graphql.resolvers.BookResolver;
import dagger.Module;
import dagger.Provides;
import jakarta.inject.Singleton;

@Module
public class ResolverModule {
    @Provides
    @Singleton
    public BookResolver providesBookResolver() {
        return new BookResolver();
    }
}
