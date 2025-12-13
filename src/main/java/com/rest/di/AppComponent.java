package com.rest.di;
import com.rest.config.AppConfig;
import com.rest.services.UserService;
import dagger.Component;
import jakarta.inject.Singleton;

@Singleton
@Component(modules = {AppModule.class})
public interface AppComponent {
    UserService userService();

    AppConfig appConfig();

    @Component.Builder
    interface Builder {
        AppComponent build();
    }

    // Factory method to build the component
    static AppComponent create() {
        return DaggerAppComponent.create();
    }
}