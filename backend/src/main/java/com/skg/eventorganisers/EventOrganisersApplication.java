package com.skg.eventorganisers;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the SKG Event Organisers backend.
 *
 * <p>The application is a modular monolith following a layered architecture:
 * REST controllers delegate to service interfaces, service implementations
 * encapsulate business rules, repositories handle persistence and PostgreSQL
 * remains the single source of truth for ticket inventory.</p>
 *
 * @author Shrikanth S Sanagoudar
 */
@SpringBootApplication
public class EventOrganisersApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventOrganisersApplication.class, args);
    }
}
