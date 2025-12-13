package com.rest.di;

import com.rest.config.AppConfig;
import com.rest.config.AppConfigLoader;
import com.rest.graphql.GraphQLProvider;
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

    @Provides
    @Singleton
    public GraphQLProvider providesGraphQLProvider() {
        return new GraphQLProvider();
    }
}