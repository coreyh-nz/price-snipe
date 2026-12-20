package nz.pricesnipe.crawler.infrastructure.support

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.postgresql.PostgreSQLContainer

/**
 * Real Postgres for integration tests. @ServiceConnection points the datasource at the container,
 * so tests use the same application.yml as the app with no URL overrides.
 *
 * Use with `@Import(TestcontainersConfiguration::class)`.
 */
@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {
    @Bean
    @ServiceConnection
    fun postgres(): PostgreSQLContainer = PostgreSQLContainer("postgres:18-alpine")
}
