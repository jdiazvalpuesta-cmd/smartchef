package es.safareyes.smartchef;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

import java.util.TimeZone;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SmartChefApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartChefApplication.class, args);
    }

    @PostConstruct
    void configurarZonaHoraria() {
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Madrid"));
    }
}
