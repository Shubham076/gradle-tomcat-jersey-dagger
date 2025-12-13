package com.rest.config;

import com.rest.di.AppComponent;
import com.rest.di.DaggerBridge;
import com.rest.filters.AuthFilter;
import com.rest.exceptions.NotFound;
import com.rest.exceptions.InternalServer;
import com.rest.resources.HealthResource;
import com.rest.resources.UserResource;
import org.glassfish.jersey.server.ResourceConfig;

public class JerseyConfig extends ResourceConfig {

    public JerseyConfig(AppComponent appComponent) {
        // 404 and Internal server handler
        register(NotFound.class);
        register(InternalServer.class);

        // Register the authentication filter (middleware)
        register(AuthFilter.class);

        // Register Jackson for JSON
        register(org.glassfish.jersey.jackson.JacksonFeature.class);

        // Register the Dagger bridge - tells Jersey to use Dagger for DI
        register(new DaggerBridge(appComponent));

        // Register resources
        register(UserResource.class);
        register(HealthResource.class);

        System.out.println("✅ Jersey configured with Dagger DI and Auth Filter");
    }
}