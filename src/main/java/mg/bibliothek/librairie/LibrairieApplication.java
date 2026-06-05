package mg.bibliothek.librairie;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée principal - Système de gestion de ventena boky (emprunt de livres)
 * Architecture: POJA-style (Plain Old Java Application) + Spring Boot + JPA
 */
@SpringBootApplication
public class LibrairieApplication {
    public static void main(String[] args) {
        SpringApplication.run(LibrairieApplication.class, args);
    }
}
