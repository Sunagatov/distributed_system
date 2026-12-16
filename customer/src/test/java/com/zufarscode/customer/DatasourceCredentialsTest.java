package com.zufarscode.customer;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mock.env.MockEnvironment;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatasourceCredentialsTest {
    private MockEnvironment configuration(String module) throws IOException {
        MockEnvironment environment = new MockEnvironment();
        new YamlPropertySourceLoader().load("application",
                new FileSystemResource("../" + module + "/src/main/resources/application.yml"))
                .forEach(source -> environment.getPropertySources().addLast(source));
        return environment;
    }

    @ParameterizedTest
    @ValueSource(strings = {"customer", "fraud", "notification"})
    void requiresExternalCredentials(String module) throws IOException {
        MockEnvironment environment = configuration(module);
        assertThrows(IllegalArgumentException.class,
                () -> environment.getRequiredProperty("spring.datasource.username"));
        assertThrows(IllegalArgumentException.class,
                () -> environment.getRequiredProperty("spring.datasource.password"));
        Map<String, Object> partial = new HashMap<>();
        partial.put("SPRING_DATASOURCE_USERNAME", UUID.randomUUID().toString());
        environment.getPropertySources().addFirst(new SystemEnvironmentPropertySource("partial", partial));
        assertThrows(IllegalArgumentException.class,
                () -> environment.getRequiredProperty("spring.datasource.password"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"customer", "fraud", "notification"})
    void resolvesCredentialsFromEnvironment(String module) throws IOException {
        MockEnvironment environment = configuration(module);
        Map<String, Object> variables = new HashMap<>();
        variables.put("SPRING_DATASOURCE_USERNAME", UUID.randomUUID().toString());
        variables.put("SPRING_DATASOURCE_PASSWORD", UUID.randomUUID().toString());
        environment.getPropertySources().addFirst(new SystemEnvironmentPropertySource("external", variables));
        assertTrue(variables.get("SPRING_DATASOURCE_USERNAME").equals(
                environment.getRequiredProperty("spring.datasource.username")));
        assertTrue(variables.get("SPRING_DATASOURCE_PASSWORD").equals(
                environment.getRequiredProperty("spring.datasource.password")));
    }
}
