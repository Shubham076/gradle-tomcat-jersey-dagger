package com.rest.di;

import com.rest.config.AppConfig;
import com.rest.config.AppConfigLoader;
import com.rest.graphql.GraphQLProvider;
import com.rest.graphql.resolvers.BookResolver;
import com.rest.services.UserService;
import dagger.Module;
import dagger.Provides;
import graphql.GraphQL;
import jakarta.inject.Singleton;

@Module
public class AppModule {

    @Provides
    @Singleton
    public UserService provideUserService() {
        return new UserService();
    }

    @Provides
    @Singleton
    public AppConfig provideAppConfig() {
        return AppConfigLoader.load();
    }

    @Singleton
    public GraphQLProvider providesGraphQLProvider(BookResolver resolver) {
        return new GraphQLProvider(resolver);
    }
}