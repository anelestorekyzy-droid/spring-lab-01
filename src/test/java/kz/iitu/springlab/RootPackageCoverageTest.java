package kz.iitu.springlab;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RootPackageCoverageTest {

    private AppProperties properties() {
        return new AppProperties(
                "Anel",
                "2401-IS",
                new AppProperties.Mail(
                        "no-reply@iitu.kz",
                        3,
                        Duration.ofSeconds(5),
                        true
                ),
                new AppProperties.Locale(
                        "kk",
                        List.of("kk", "ru", "en")
                )
        );
    }

    @Test
    void shouldReadAppProperties() {
        AppProperties props = properties();

        assertEquals("Anel", props.owner());
        assertEquals("2401-IS", props.group());
        assertEquals("no-reply@iitu.kz", props.mail().from());
        assertEquals(3, props.mail().retryCount());
        assertEquals(Duration.ofSeconds(5), props.mail().timeout());
        assertTrue(props.mail().enabled());
        assertEquals("kk", props.locale().defaultLocale());
        assertEquals(List.of("kk", "ru", "en"),
                props.locale().supported());
    }

    @Test
    void shouldReturnDevelopmentBanner() {
        EnvironmentBanner banner = new EnvironmentBanner();
        assertEquals("DEVELOPMENT", banner.devBanner());
    }

    @Test
    void shouldReturnProductionBanner() {
        EnvironmentBanner banner = new EnvironmentBanner();
        assertEquals("PRODUCTION", banner.prodBanner());
    }

    @Test
    void shouldReturnDefaultBanner() {
        EnvironmentBanner banner = new EnvironmentBanner();
        assertEquals("DEFAULT", banner.defaultBanner());
    }

    @Test
    void shouldReturnConfiguration() {
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("server.port", "8081");
        environment.setActiveProfiles("dev");

        Lab3Controller controller =
                new Lab3Controller(properties(), environment);

        Map<String, Object> result = controller.config();

        assertEquals("Anel", result.get("owner"));
        assertEquals("2401-IS", result.get("group"));
        assertEquals("no-reply@iitu.kz", result.get("mailFrom"));
        assertEquals(3, result.get("retryCount"));
        assertEquals("PT5S", result.get("timeout"));
        assertEquals(true, result.get("enabled"));
        assertEquals("kk", result.get("defaultLocale"));
        assertEquals(List.of("kk", "ru", "en"),
                result.get("supportedLocales"));
        assertEquals("8081", result.get("serverPort"));
        assertEquals(List.of("dev"), result.get("activeProfiles"));
    }

    @Test
    void shouldReturnDefaultPort() {
        MockEnvironment environment = new MockEnvironment();

        Lab3Controller controller =
                new Lab3Controller(properties(), environment);

        Map<String, Object> result = controller.config();

        assertEquals("8080", result.get("serverPort"));
        assertEquals(List.of(), result.get("activeProfiles"));
    }

    @Test
    void shouldCreateApplicationInstance() {
        assertNotNull(new SpringLab01Application());
    }
}
