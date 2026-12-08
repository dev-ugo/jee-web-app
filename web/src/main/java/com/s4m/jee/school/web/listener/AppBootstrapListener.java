package com.s4m.jee.school.web.listener;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import com.s4m.jee.school.persistence.DatabaseInitializer;

/**
 * Application lifecycle listener that exposes the active runtime profile ({@code dev} or {@code prod})
 * and triggers idempotent schema and default-account initialization on startup.
 */
@WebListener
public class AppBootstrapListener implements ServletContextListener {

    /**
     * Creates the bootstrap listener.
     */
    public AppBootstrapListener() {
    }

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        String profile = System.getenv("APP_PROFILE");
        if (profile == null || profile.isBlank()) {
            profile = "dev";
        }
        sce.getServletContext().setAttribute("appProfile", profile.trim().toLowerCase());
        DatabaseInitializer.ensureSchemaAndSeed();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // No persistent resources to close explicitly.
    }
}
