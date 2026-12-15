package api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Point d'entrée de l'API REST. Démarre sur http://localhost:8080. */
@SpringBootApplication
public class RpgApplication {

    public static void main(String[] args) {
        SpringApplication.run(RpgApplication.class, args);
    }
}
