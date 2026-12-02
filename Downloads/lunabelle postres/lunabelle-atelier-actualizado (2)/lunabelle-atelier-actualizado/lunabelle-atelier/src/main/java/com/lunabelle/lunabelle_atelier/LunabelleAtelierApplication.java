
package com.lunabelle.lunabelle_atelier;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
        "com.lunabelle.lunabelle_atelier",
        "com.controller",
        "service"
})
@EntityScan(basePackages = "com.model")
@EnableJpaRepositories(basePackages = "com.repository")
public class LunabelleAtelierApplication {

    public static void main(String[] args) {
        SpringApplication.run(LunabelleAtelierApplication.class, args);
    }
}
