package com.hostel.maintenance.user;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@TestPropertySource(properties = {
    // H2 in-memory replaces PostgreSQL for this context-load test
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    // Disable Cloud SQL socket factory (GCP only)
    "spring.jpa.properties.hibernate.connection.provider_class=",
    // Disable service discovery and config server for the test
    "eureka.client.enabled=false",
    "spring.cloud.config.enabled=false",
    "spring.config.import=",
    "jwt.secret=test-secret-value-that-is-at-least-32-chars",
    "jwt.expiration-ms=86400000"
})
class UserServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
