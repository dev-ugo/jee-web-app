package com.s4m.jee.studentmanagement.web.listener;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import com.s4m.jee.studentmanagement.persistence.DatabaseInitializer;

/**
 * Écouteur de cycle de vie démarrant l'initialisation idempotente du schéma SQL,
 * des comptes par défaut et du profil applicatif ({@code dev} ou {@code prod}).
 */
@WebListener
public class AppBootstrapListener implements ServletContextListener {

    /**
     * Crée l'écouteur de démarrage applicatif.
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
        // Aucune ressource persistante à libérer explicitement
    }
}
