package kz.iitu.springlab.catalog;

import kz.iitu.springlab.config.CacheConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.cache.CacheAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cache.CacheManager;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(
        classes = {
                CacheConfig.class,
                CacheAutoConfiguration.class,
                CatalogueService.class,
                BookService.class
        },
        properties = {
                "spring.cache.type=caffeine",
                "spring.cache.cache-names=books"
        }
)
class CatalogueCacheTest {

    @Autowired
    private CatalogueService catalogueService;

    @Autowired
    private BookService bookService;

    @Autowired
    private CacheManager cacheManager;

    @MockBean
    private BookRepository bookRepository;

    @MockBean
    private CatalogueRepository catalogueRepository;

    @MockBean
    private SearchIndexService searchIndexService;

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void cacheHitAndEviction() {

        var cache = cacheManager.getCache("books");
        assertNotNull(cache);
        cache.clear();

        Book book = new Book(
                1L,
                "Effective Java",
                "Joshua Bloch",
                2018,
                "admin"
        );

        Book savedBook = new Book(
                4L,
                "Java Basics",
                "Test Author",
                2026,
                "admin"
        );

        when(catalogueRepository.search("Java"))
                .thenReturn(List.of(book))
                .thenReturn(List.of(book, savedBook));

        when(bookRepository.save(any(Book.class)))
                .thenReturn(savedBook);

        when(searchIndexService.updateIndex(savedBook.id()))
                .thenReturn(
                        CompletableFuture.completedFuture(null)
                );

        catalogueService.search("Java");
        catalogueService.search("Java");

        verify(catalogueRepository, times(1))
                .search("Java");

        System.out.println("CACHE HIT TEST PASSED");

        bookService.create(new Book(
                null,
                "Java Basics",
                "Test Author",
                2026
        ));

        verify(searchIndexService)
                .updateIndex(savedBook.id());

        assertNull(cache.get("java"));

        List<Book> updated =
                catalogueService.search("Java");

        assertEquals(2, updated.size());

        verify(catalogueRepository, times(2))
                .search("Java");

        System.out.println("CACHE EVICTION TEST PASSED");
        System.out.println("INDEX UPDATE INVOCATION TEST PASSED");
    }
}