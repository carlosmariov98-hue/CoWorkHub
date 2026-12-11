package com.coworkhub.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class AppConfig {

    /**
     * Reloj principal de la aplicación, en la zona horaria del coworking.
     * Se inyecta en lugar de usar LocalDateTime.now(), para poder fijar la hora en las pruebas
     * (RN-03 y RN-08 dependen de "ahora").
     */
    @Bean
    @Primary
    public Clock clock(@Value("${coworkhub.timezone}") String timezone) {
        return Clock.system(ZoneId.of(timezone));
    }

    /**
     * Reloj en UTC para los timestamps del cuerpo de error ("2030-06-03T13:00:00Z").
     * Se inyecta con @Qualifier("utcClock").
     */
    @Bean("utcClock")
    public Clock utcClock() {
        return Clock.systemUTC();
    }

    /** Codificador de contraseñas con BCrypt. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}