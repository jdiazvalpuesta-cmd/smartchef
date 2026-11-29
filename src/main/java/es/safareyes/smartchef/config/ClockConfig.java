package es.safareyes.smartchef.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ClockConfig {

    public static final ZoneId ZONA = ZoneId.of("Europe/Madrid");

    @Bean
    public Clock clock() {
        return Clock.system(ZONA);
    }
}
