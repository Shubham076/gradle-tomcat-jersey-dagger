package com.rest.di;

import com.rest.config.AppConfig;
import com.rest.graphql.GraphQLProvider;
import com.rest.graphql.resolvers.BookResolver;
import com.rest.services.UserService;
import org.glassfish.hk2.utilities.binding.AbstractBinder;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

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
        // Bind UserService from Dagger to Jersey's HK2 manual
//        bind(appComponent.appConfig()).to(AppConfig.class);
//        bind(appComponent.graphqlProvider()).to(GraphQLProvider.class);
//        bind(appComponent.bookResolver()).to(BookResolver.class);
//        bind(appComponent.userService()).to(UserService.class);

        // Auto-discover and bind all methods from AppComponent
        for (Method method : AppComponent.class.getDeclaredMethods()) {
            // Skip builder methods and static methods
            if (shouldSkipMethod(method)) {
                continue;
            }

            try {
                Object instance = method.invoke(appComponent);
                Class<?> returnType = method.getReturnType();
                bind(instance).to((Class)returnType);
            } catch (Exception e) {
                System.err.println("Failed to bind: " + method.getName() + " - " + e.getMessage());
            }
        }
    }

    private boolean shouldSkipMethod(Method method) {
        String methodName = method.getName();
        return  methodName.equals("build") ||
                methodName.equals("create") ||
                methodName.equals("hashCode") ||
                methodName.equals("equals") ||
                methodName.equals("toString") ||
                Modifier.isStatic(method.getModifiers());
    }
}