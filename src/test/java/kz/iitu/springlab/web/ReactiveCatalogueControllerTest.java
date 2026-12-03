
package kz.iitu.springlab.web;

import kz.iitu.springlab.catalog.Book;
import kz.iitu.springlab.catalog.CatalogueService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReactiveCatalogueControllerTest {

    private CatalogueService service;
    private ReactiveCatalogueController controller;

    private final Book book = new Book(
            1L, "Effective Java",
            "Joshua Bloch", 2018, "admin"
    );

    @BeforeEach
    void setUp() {

        service = mock(CatalogueService.class);

        controller = new ReactiveCatalogueController(service);
    }

    @Test
    void shouldReturnMonoSearchResult() {

        when(service.search("Java"))
                .thenReturn(List.of(book));

        List<Book> result = controller.search("Java")
                .block(Duration.ofSeconds(5));

        assertNotNull(result);
        assertEquals(List.of(book), result);

        verify(service).search("Java");
    }

    @Test
    void shouldReturnEmptyMonoResult() {

        when(service.search("Unknown"))
                .thenReturn(List.of());

        List<Book> result = controller.search("Unknown")
                .block(Duration.ofSeconds(5));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnFluxOfBooks() {

        Book second = new Book(
                2L, "Clean Code",
                "Robert Martin", 2008, "user"
        );

        when(service.search(""))
                .thenReturn(List.of(book, second));

        List<Book> result = controller.books()
                .collectList()
                .block(Duration.ofSeconds(5));

        assertNotNull(result);
        assertEquals(List.of(book, second), result);

        verify(service).search("");
    }

    @Test
    void shouldReturnEmptyFlux() {

        when(service.search(""))
                .thenReturn(List.of());

        List<Book> result = controller.books()
                .collectList()
                .block(Duration.ofSeconds(5));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
