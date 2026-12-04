package com.chibchaweb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Punto de entrada del backend de ChibchaWeb (Spring Boot). */
@SpringBootApplication
public class ChibchaWebApplication {

    /**
     * Arranca la aplicación Spring Boot.
     *
     * @param args argumentos de la línea de comandos
     */
    public static void main(String[] args) {
        SpringApplication.run(ChibchaWebApplication.class, args);
    }
}
