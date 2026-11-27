package fr.bpce.digital.outilfeedback;

import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.SpringApplication;

/**
 * Point d'entrée de l'application Spring Boot Outil Feedback.
 *
 * <p>Étend {@link SpringBootServletInitializer} pour permettre le déploiement
 * dans un conteneur de servlet externe (ex. Tomcat) en plus du mode autonome.</p>
 *
 * @see org.springframework.boot.SpringApplication
 * @since 1.0
 */
@SpringBootApplication
public class FeedbackApplication extends SpringBootServletInitializer {

    /**
     * Point d'entrée JVM. Démarre le contexte Spring Boot.
     *
     * @param args les arguments de ligne de commande transmis à Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(FeedbackApplication.class, args);
    }
}
