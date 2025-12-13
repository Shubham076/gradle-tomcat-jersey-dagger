package com.rest.di;

import com.rest.config.AppConfig;
import com.rest.graphql.GraphQLProvider;
import com.rest.services.UserService;
import org.glassfish.hk2.utilities.binding.AbstractBinder;

/**
 * Bridge between Dagger and Jersey's HK2 DI system.
 * This tells Jersey how to get instances from Dagger.

 * The AbstractBinder class is the formal contract used to register custom dependency injection rules with Jersey's internal DI container (HK2).
 * Role: It acts as a bridge or adapter, allowing you to introduce objects and rules that are not handled by HK2's default scanning. This is essential for integrating external DI frameworks (like Dagger, as in your case), custom factories, or specific singleton instances.
 * configure() Method
 * The configure() method, which you must override in your custom binder, is the binding registry.
 * Role: This is where you write the explicit mapping rules. You use the bind().to() syntax to tell HK2: "When you see a request for X, resolve it using Y."
 */
public class DaggerBridge extends AbstractBinder {

    private final AppComponent appComponent;

    public DaggerBridge(AppComponent appComponent) {
        this.appComponent = appComponent;
    }

    @Override
    protected void configure() {
        // Bind UserService from Dagger to Jersey's HK2
        bind(appComponent.userService()).to(UserService.class);
        bind(appComponent.appConfig()).to(AppConfig.class);
        bind(appComponent.graphqlProvider()).to(GraphQLProvider.class);
    }
}