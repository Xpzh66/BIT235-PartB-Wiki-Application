package com.bit235.wiki;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the BIT235 wiki application.
 * Spring Boot starts the embedded Tomcat server, JPA/H2 and the Thymeleaf engine.
 */
@SpringBootApplication
public class WikiApplication {

    public static void main(String[] args) {
        SpringApplication.run(WikiApplication.class, args);
    }
}
