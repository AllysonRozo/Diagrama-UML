
package com.lunabelle.lunabelle_atelier;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@EntityScan(basePackages = "com.model")
public class JpaTestConfig {
}
