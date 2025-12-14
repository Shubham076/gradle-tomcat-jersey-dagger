package com.rest.di;
import com.rest.config.AppConfig;
import com.rest.graphql.GraphQLProvider;
import com.rest.graphql.resolvers.BookResolver;
import com.rest.services.UserService;
import dagger.Component;
import graphql.GraphQL;
import jakarta.inject.Singleton;

@Singleton
@Component(modules = {AppModule.class, ResolverModule.class})
public interface AppComponent {
    UserService userService();

    AppConfig appConfig();

    GraphQLProvider graphqlProvider();

    BookResolver bookResolver();

    @Component.Builder
    interface Builder {
        AppComponent build();
    }

    // Factory method to build the component
    static AppComponent create() {
        return DaggerAppComponent.create();
    }
}