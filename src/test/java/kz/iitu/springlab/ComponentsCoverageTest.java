package kz.iitu.springlab;

import kz.iitu.springlab.notify.*;
import kz.iitu.springlab.scope.*;
import kz.iitu.springlab.lifecycle.LifecycleDemo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComponentsCoverageTest {

    @Test
    void consoleNotifier() {
        var n = new ConsoleNotifier();
        assertEquals("console", n.channel());
        assertEquals("console: Hello", n.send("Hello"));
    }

    @Test
    void emailNotifier() {
        var n = new EmailNotifier();
        assertEquals("email", n.channel());
        assertEquals("email: Hello", n.send("Hello"));
    }

    @Test
    void maskingNotifier() {
        var n = new MaskingNotifier();
        n.init();
        assertEquals("masking", n.channel());
        assertEquals("masking: Code ***", n.send("Code 123"));
    }

    @Test
    void noopNotifier() {
        var n = new NoopNotifier();
        assertEquals("noop", n.channel());
        assertEquals("noop", n.send("Hello"));
    }

    @Test
    void notificationService() {
        var email = new EmailNotifier();
        var console = new ConsoleNotifier();
        var masking = new MaskingNotifier();
        var noop = new NoopNotifier();

        var service = new NotificationService(
                email, console, masking,
                List.of(console, email, masking, noop),
                Map.of("console", console,
                       "email", email,
                       "masking", masking,
                       "noop", noop));

        assertEquals("email: Hi", service.viaPrimary("Hi"));
        assertEquals("console: Hi", service.viaConsole("Hi"));
        assertEquals("masking: ***", service.viaMasking("123"));

        assertEquals(
                List.of("console: Hi", "email: Hi",
                        "masking: Hi", "noop"),
                service.viaAll("Hi"));

        assertEquals(
                Set.of("console", "email", "masking", "noop"),
                service.names());
    }

    @Test
    void ticketScope() {
        Ticket direct = new Ticket();

        @SuppressWarnings("unchecked")
        ObjectProvider<Ticket> provider =
                mock(ObjectProvider.class);

        Ticket first = new Ticket();
        Ticket second = new Ticket();

        when(provider.getObject())
                .thenReturn(first, second);

        var office = new TicketOffice(direct, provider);
        var result = office.demo();

        assertEquals(8, direct.id().length());
        assertEquals(List.of(direct.id(), direct.id()),
                result.get("injectedDirectly"));

        assertEquals(List.of(first.id(), second.id()),
                result.get("viaProvider"));

        assertEquals(System.identityHashCode(office),
                result.get("office"));

        verify(provider, times(2)).getObject();
    }

    @Test
    void lifecycle() {
        var demo = new LifecycleDemo(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        assertEquals(1, demo.events().size());

        demo.init();
        demo.destroy();

        assertEquals(List.of(
                "1. Constructor called",
                "2. @PostConstruct executed",
                "3. @PreDestroy executed"
        ), demo.events());

        demo.events().clear();
        assertEquals(3, demo.events().size());
    }
}
