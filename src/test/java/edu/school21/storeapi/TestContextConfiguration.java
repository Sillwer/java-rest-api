package edu.school21.storeapi;

import org.springframework.boot.test.context.TestConfiguration;
import org.testcontainers.containers.PostgreSQLContainer;

@TestConfiguration
public class TestContextConfiguration {

    public static final PostgreSQLContainer<?> POSTGRESQL_CONTAINER;

    static {
        POSTGRESQL_CONTAINER =
                new PostgreSQLContainer<>("postgres:17-alpine")
                        .withUsername("postgres")
                        .withInitScript("db/schema.sql")
                        .withReuse(true);

        POSTGRESQL_CONTAINER.start();
    }

}
