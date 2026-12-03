
package kz.iitu.springlab.web;

import kz.iitu.springlab.catalog.Book;
import kz.iitu.springlab.catalog.CatalogueService;
import kz.iitu.springlab.catalog.SearchIndexService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatalogueControllerTest {

    private CatalogueService catalogueService;
    private SearchIndexService searchIndexService;
    private CatalogueController controller;

    @BeforeEach
    void setUp() {

        catalogueService = mock(CatalogueService.class);
        searchIndexService = mock(SearchIndexService.class);

        controller = new CatalogueController(
                catalogueService,
                searchIndexService
        );
    }

    @Test
    void shouldSearchBooks() {

        Book book = new Book(
                1L, "Effective Java",
                "Joshua Bloch", 2018, "admin"
        );

        when(catalogueService.search("Java"))
                .thenReturn(List.of(book));

        List<Book> result = controller.search("Java");

        assertEquals(1, result.size());
        assertEquals("Effective Java", result.get(0).title());

        verify(catalogueService).search("Java");

        System.out.println("CATALOGUE SEARCH TEST PASSED");
    }

    @Test
    void shouldReturnThreadInformation() {

        Map<String, Object> result = controller.threadInfo();

        assertEquals(
                Thread.currentThread().getName(),
                result.get("threadName")
        );

        assertEquals(
                Thread.currentThread().isVirtual(),
                result.get("virtual")
        );

        assertEquals(
                Thread.currentThread().threadId(),
                result.get("threadId")
        );

        System.out.println("THREAD INFO TEST PASSED");
    }

    @Test
    void shouldExecuteAsyncDemo() {

        when(searchIndexService.updateIndex(1L))
                .thenReturn(CompletableFuture.completedFuture(null));

        Map<String, Object> result = controller.asyncDemo(1L);

        assertEquals("ASYNC", result.get("mode"));
        assertEquals(1L, result.get("bookId"));
        assertNotNull(result.get("responseTimeMs"));

        verify(searchIndexService).updateIndex(1L);

        System.out.println("ASYNC CONTROLLER TEST PASSED");
    }

    @Test
    void shouldExecuteSelfInvocation() {

        Map<String, Object> result =
                controller.selfInvocation(1L);

        assertEquals("SELF INVOCATION", result.get("mode"));
        assertEquals(1L, result.get("bookId"));
        assertNotNull(result.get("responseTimeMs"));

        verify(searchIndexService).selfInvocation(1L);

        System.out.println("SELF INVOCATION CONTROLLER TEST PASSED");
    }
}
