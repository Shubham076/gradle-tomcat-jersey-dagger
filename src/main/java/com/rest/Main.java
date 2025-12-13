package com.rest;

import com.rest.config.AppConfig;
import com.rest.config.JerseyConfig;
import com.rest.config.LoggingConfig;
import com.rest.di.AppComponent;
import com.rest.logger.JsonLogger;
import com.rest.resources.ErrorResource;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.ErrorPage;
import org.glassfish.jersey.servlet.ServletContainer;
import org.slf4j.bridge.SLF4JBridgeHandler;

import java.util.concurrent.Executors;

public class Main {

    static {
        // Optionally remove existing handlers attached to the JUL root logger
        SLF4JBridgeHandler.removeHandlersForRootLogger();

        // Bridge JUL to SLF4J
        SLF4JBridgeHandler.install();
    }
    private static final JsonLogger log = new JsonLogger(Main.class);

    public static void main(String[] args) throws Exception {

        // Initialize Dagger
        AppComponent appComponent = AppComponent.create();
        log.info(msg -> msg
            .withEvent("Dagger component initialized")
            .withKey("status", "success")
        );

        AppConfig config = appComponent.appConfig();
        LoggingConfig.configure(config.logging);
        int port = config.server.port;

        // Create Tomcat instance
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.getConnector(); // Trigger connector creation
        registerShutdownHook(tomcat, config);

        // Configure virtual threads for the connector
        configureVirtualThreads(tomcat.getConnector());
        log.info(msg -> msg
            .withEvent("Virtual threads configured for request handling")
            .withKey("status", "success")
        );

        // Create context
        Context context = tomcat.addContext("", "/tmp");

        // Add Jersey servlet
        JerseyConfig jerseyConfig = new JerseyConfig(appComponent);
        Tomcat.addServlet(context, "jersey", new ServletContainer(jerseyConfig));
        context.addServletMappingDecoded("/*", "jersey");
        configureErrorHandling(context);
        
        log.info(msg -> msg
            .withEvent("Jersey configured with Dagger DI and Auth Filter")
            .withKey("status", "success")
        );
        // Start server
        tomcat.start();

        log.info((msg) -> msg
                .withEvent("🎉 Server started successfully!")
                .withKey("host", "localhost")
                .withKey("port", port)
        );

        tomcat.getServer().await();
    }

    private static void configureVirtualThreads(Connector connector) {
        // Use virtual thread executor for handling requests
        var executor = Executors.newVirtualThreadPerTaskExecutor();
        connector.getProtocolHandler().setExecutor(executor);
    }

    private static void configureErrorHandling(Context context) {
        // Add error handler servlet
        Tomcat.addServlet(context, "errorHandler", new ErrorResource());
        context.addServletMappingDecoded("/error", "errorHandler");

        // Configure error pages
//        ErrorPage error500 = new ErrorPage();
//        error500.setErrorCode(500);
//        error500.setLocation("/error");
//        context.addErrorPage(error500);
//
        ErrorPage error404 = new ErrorPage();
        error404.setErrorCode(404);
        error404.setLocation("/error");
        context.addErrorPage(error404);

        // Catch-all for exceptions
        ErrorPage errorException = new ErrorPage();
        errorException.setExceptionType("java.lang.Throwable");
        errorException.setLocation("/error");
        context.addErrorPage(errorException);

        log.info(msg -> msg
            .withEvent("Custom JSON error handler configured")
            .withKey("status", "success")
        );
    }

    private static void registerShutdownHook(Tomcat tomcat, AppConfig config) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info(msg -> msg
                .withEvent("Shutdown signal received")
                .withKey("action", "stopping server")
                .withKey("status", "in_progress")
            );

            try {
                tomcat.getConnector().pause();
                log.info(msg -> msg
                    .withEvent("Server paused")
                    .withKey("status", "paused")
                    .withKey("detail", "no new requests accepted")
                );

                // Use configured grace period
                long gracePeriod = config.server.shutdownGracePeriodMs;
                log.info(msg -> msg
                    .withEvent("Waiting for in-flight requests")
                    .withKey("grace_period_ms", gracePeriod)
                );
                Thread.sleep(gracePeriod);

                tomcat.stop();
                log.info(msg -> msg
                    .withEvent("Tomcat stopped")
                    .withKey("status", "stopped")
                );

                tomcat.destroy();
                log.info(msg -> msg
                    .withEvent("Tomcat destroyed")
                    .withKey("status", "destroyed")
                );

                log.info(msg -> msg
                    .withEvent("Server shutdown complete")
                    .withKey("status", "shutdown_complete")
                );

            } catch (LifecycleException e) {
                log.error(msg -> msg
                    .withEvent("Error during shutdown")
                    .withKey("error", e.getMessage())
                    .withKey("status", "error")
                );
            } catch (InterruptedException e) {
                log.warn(msg -> msg
                    .withEvent("Shutdown interrupted")
                    .withKey("status", "interrupted")
                );
                Thread.currentThread().interrupt();
            }
        }, "shutdown-hook"));
    }
}