
package kz.iitu.springlab.catalog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SearchIndexServiceTest {

    private BookRepository repository;
    private SearchIndexService service;

    @BeforeEach
    void setUp() {
        repository = mock(BookRepository.class);
        service = new SearchIndexService(repository);
    }

    @Test
    void shouldUpdateIndex() {

        Book book = new Book(
                1L, "Effective Java",
                "Joshua Bloch", 2018, "admin"
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(book));

        service.updateIndex(1L).join();

        assertEquals(
                "effective java joshua bloch",
                service.getSearchIndex().get(1L)
        );

        verify(repository).findById(1L);

        System.out.println("INDEX UPDATE TEST PASSED");
    }

    @Test
    void shouldHandleMissingBook() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        service.updateIndex(99L).join();

        assertTrue(service.getSearchIndex().isEmpty());

        System.out.println("MISSING BOOK TEST PASSED");
    }

    @Test
    void shouldRemoveIndex() {

        Book book = new Book(
                1L, "Java Basics",
                "Test Author", 2026, "admin"
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(book));

        service.updateIndex(1L).join();

        assertTrue(service.getSearchIndex().containsKey(1L));

        service.removeIndex(1L).join();

        assertFalse(service.getSearchIndex().containsKey(1L));

        System.out.println("INDEX REMOVE TEST PASSED");
    }

    @Test
    void shouldExecuteSelfInvocation() {

        Book book = new Book(
                1L, "Effective Java",
                "Joshua Bloch", 2018, "admin"
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(book));

        service.selfInvocation(1L);

        assertTrue(service.getSearchIndex().containsKey(1L));

        verify(repository).findById(1L);

        System.out.println("SELF INVOCATION TEST PASSED");
    }
}
