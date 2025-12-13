package com.rest.config;

import com.rest.models.config.Auth;
import com.rest.models.config.Logging;
import com.rest.models.config.Server;

public class AppConfig {
    public Server server = new Server();
    public Auth auth = new Auth();
    public Logging logging = new Logging();
}
