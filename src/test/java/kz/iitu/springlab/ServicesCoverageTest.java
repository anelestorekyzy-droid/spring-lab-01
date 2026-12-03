package kz.iitu.springlab;

import kz.iitu.springlab.service.CatalogService;
import kz.iitu.springlab.service.MemberService;
import kz.iitu.springlab.controller.CatalogController;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ServicesCoverageTest {

    @Test
    void findItem() {
        var service = new CatalogService();

        assertEquals("Item no. 1", service.findById(1));
    }

    @Test
    void findAllItems() {
        var service = new CatalogService();

        assertEquals(
                List.of("Item no. 1", "Item no. 2", "Item no. 3"),
                service.findAll(3));
    }

    @Test
    void removeItem() {
        var service = new CatalogService();

        assertEquals("Removed item no. 1", service.remove(1));

        assertThrows(IllegalArgumentException.class,
                () -> service.remove(0));
    }

    @Test
    void removeTwice() {
        var service = new CatalogService();

        assertEquals(
                "Removed item no. 1; Removed item no. 2",
                service.removeTwice(1));
    }

    @Test
    void removeTwiceFixed() {
        var service = new CatalogService();
        var self = mock(CatalogService.class);

        when(self.remove(1)).thenReturn("Removed item no. 1");
        when(self.remove(2)).thenReturn("Removed item no. 2");

        ReflectionTestUtils.setField(service, "self", self);

        assertEquals(
                "Removed item no. 1; Removed item no. 2",
                service.removeTwiceFixed(1));

        verify(self).remove(1);
        verify(self).remove(2);
    }

    @Test
    void interruptedSleep() {
        var service = new CatalogService();

        Thread.currentThread().interrupt();

        try {
            assertEquals("Item no. 1", service.findById(1));
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void membership() {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        var service = new MemberService(
                Clock.fixed(now, ZoneOffset.UTC));

        assertTrue(service.isMembershipActive(now.plusSeconds(60)));
        assertFalse(service.isMembershipActive(now.minusSeconds(60)));
        assertFalse(service.isMembershipActive(now));

        assertThrows(IllegalArgumentException.class,
                () -> service.isMembershipActive(null));
    }

    @Test
    void catalogController() {
        var service = mock(CatalogService.class);
        var controller = new CatalogController(service);

        when(service.findById(1)).thenReturn("Item no. 1");
        when(service.findAll(2)).thenReturn(List.of("A", "B"));
        when(service.remove(1)).thenReturn("removed");
        when(service.removeTwice(1)).thenReturn("twice");
        when(service.removeTwiceFixed(1)).thenReturn("fixed");

        assertEquals("Item no. 1", controller.getItem(1));
        assertEquals(List.of("A", "B"), controller.getItems(2));
        assertEquals("removed", controller.removeItem(1));
        assertEquals("twice", controller.removeTwice(1));
        assertEquals("fixed", controller.removeTwiceFixed(1));

        assertEquals("false",
                controller.proxyInfo().get("isAopProxy"));

        assertEquals("false",
                controller.proxyInfo().get("isCglib"));
    }
}
