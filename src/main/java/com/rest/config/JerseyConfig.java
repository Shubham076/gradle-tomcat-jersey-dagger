package com.rest.config;

import com.rest.di.AppComponent;
import com.rest.di.DaggerBridge;
import com.rest.filters.AuthFilter;
import com.rest.filters.RequestLogger;
import com.rest.exceptions.NotFound;
import com.rest.exceptions.InternalServer;
import com.rest.routes.GraphQLResource;
import com.rest.logger.AppLogger;
import com.rest.routes.HealthResource;
import com.rest.routes.UserResource;
import org.glassfish.jersey.server.ResourceConfig;

import java.util.List;

public class JerseyConfig extends ResourceConfig {
    private final AppLogger log = new AppLogger(JerseyConfig.class);

    public JerseyConfig(AppComponent appComponent) {
        // 404 and Internal server handler
        register(NotFound.class);
        register(InternalServer.class);

        // Register the authentication filter (middleware)
        register(AuthFilter.class, 2);
        register(RequestLogger.class, 1);

        // Register Jackson for JSON
        register(org.glassfish.jersey.jackson.JacksonFeature.class);

        // Register the Dagger bridge - tells Jersey to use Dagger for DI
        register(new DaggerBridge(appComponent));

        // Register resources
        register(UserResource.class);
        register(HealthResource.class);
        register(GraphQLResource.class);

        logRegisteredResources();
    }


    private void logRegisteredResources() {
        List<String> resources = getClasses().stream()
                .filter(c -> c.getPackageName().startsWith("com.rest.routes"))
                .map(Class::getSimpleName)
                .sorted()
                .toList();

        for (String resource : resources) {
            log.info(m -> m.withEvent("registered resource")
                    .withKey("class", resource));
        }
    }
}