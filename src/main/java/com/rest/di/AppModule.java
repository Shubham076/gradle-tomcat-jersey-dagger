package com.rest.di;

import com.rest.config.AppConfig;
import com.rest.config.AppConfigLoader;
import com.rest.services.UserService;
import dagger.Module;
import dagger.Provides;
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
}