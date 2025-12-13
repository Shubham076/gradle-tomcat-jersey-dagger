package com.rest;

import com.rest.config.AppConfig;
import com.rest.config.JerseyConfig;
import com.rest.config.LoggingConfig;
import com.rest.di.AppComponent;
import com.rest.logger.AppLogger;
import com.rest.routes.ErrorResource;
import org.apache.catalina.Context;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.ErrorPage;
import org.glassfish.jersey.servlet.ServletContainer;
import org.slf4j.bridge.SLF4JBridgeHandler;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    static {
        // Bridge JUL → SLF4J (Tomcat uses JUL internally)
        SLF4JBridgeHandler.removeHandlersForRootLogger();
        SLF4JBridgeHandler.install();
    }

    private static final AppLogger log = new AppLogger(Main.class);
    private static ExecutorService requestExecutor;

    public static void main(String[] args) throws Exception {
        // Initialize DI
        AppComponent appComponent = AppComponent.create();
        AppConfig config = appComponent.appConfig();
        LoggingConfig.configure(config.logging);
        int port = config.server.port;

        // Create Tomcat
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);

        // Force connector creation early
        Connector connector = tomcat.getConnector();

        // Configure virtual threads
        configureVirtualThreads(connector);

        // Register shutdown hook
        registerShutdownHook(tomcat, config);

        // Root context
        Context context = tomcat.addContext("", "/tmp");

        // Jersey
        JerseyConfig jerseyConfig = new JerseyConfig(appComponent);
        Tomcat.addServlet(context, "jersey", new ServletContainer(jerseyConfig));
        context.addServletMappingDecoded("/*", "jersey");

        // Error handling
        configureErrorHandling(context);

        // Start server
        tomcat.start();

        log.info(msg -> msg
                .withEvent("Server started successfully")
                .withKey("host", "localhost")
                .withKey("port", port)
        );

        // Block main thread
        tomcat.getServer().await();
    }

    private static void configureVirtualThreads(Connector connector) {
        requestExecutor = Executors.newVirtualThreadPerTaskExecutor();
        connector.getProtocolHandler().setExecutor(requestExecutor);

        log.info(msg -> msg
                .withEvent("Virtual threads enabled")
                .withKey("executor", "virtual")
        );
    }

    private static void configureErrorHandling(Context context) {
        Tomcat.addServlet(context, "errorHandler", new ErrorResource());
        context.addServletMappingDecoded("/error", "errorHandler");

        ErrorPage error404 = new ErrorPage();
        error404.setErrorCode(404);
        error404.setLocation("/error");
        context.addErrorPage(error404);

        ErrorPage errorException = new ErrorPage();
        errorException.setExceptionType("java.lang.Throwable");
        errorException.setLocation("/error");
        context.addErrorPage(errorException);

        log.info(msg -> msg.withEvent("Custom JSON error handler configured"));
    }

    // -------------------------
    // Graceful shutdown
    // -------------------------

    private static void registerShutdownHook(Tomcat tomcat, AppConfig config) {

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {

            log.info(msg -> msg
                    .withEvent("Shutdown signal received")
                    .withKey("phase", "init")
            );

            try {
                // Stop accepting new requests
                Connector connector = tomcat.getConnector();
                connector.pause();

                log.info(msg -> msg
                        .withEvent("Connector paused")
                        .withKey("status", "no_new_requests")
                );

                // Fixed grace period
                long grace = config.server.shutdownGracePeriodMs;
                log.info(msg -> msg
                        .withEvent("Grace period started")
                        .withKey("grace_period_ms", grace)
                );

                Thread.sleep(grace);

                // Shutdown executor
                if (requestExecutor != null) {
                    requestExecutor.shutdown();
                    requestExecutor.awaitTermination(5, TimeUnit.SECONDS);

                    log.info(msg -> msg
                            .withEvent("Request executor shutdown")
                            .withKey("status", "terminated")
                    );
                }

                // Stop & destroy Tomcat
                tomcat.stop();
                tomcat.destroy();

                log.info(msg -> msg
                        .withEvent("Shutdown complete")
                        .withKey("status", "success")
                );

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn(msg -> msg
                        .withEvent("Shutdown interrupted")
                );
            } catch (Exception e) {
                log.error(msg -> msg
                        .withEvent("Shutdown failed")
                        .withKey("error", e.getMessage())
                );
            }

        }, "shutdown-hook"));
    }
}
