
package kz.iitu.springlab.web;

import kz.iitu.springlab.catalog.Book;
import kz.iitu.springlab.catalog.CatalogueService;
import kz.iitu.springlab.catalog.SearchIndexService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalogue")
public class CatalogueController {

    private final CatalogueService catalogueService;
    private final SearchIndexService searchIndexService;

    public CatalogueController(
            CatalogueService catalogueService,
            SearchIndexService searchIndexService) {

        this.catalogueService = catalogueService;
        this.searchIndexService = searchIndexService;
    }

    @GetMapping("/search")
    public List<Book> search(
            @RequestParam(defaultValue = "") String query) {

        return catalogueService.search(query);
    }

    @GetMapping("/thread")
    public Map<String, Object> threadInfo() {

        Thread thread = Thread.currentThread();

        return Map.of(
                "threadName", thread.getName(),
                "virtual", thread.isVirtual(),
                "threadId", thread.threadId()
        );
    }

    @PostMapping("/async-demo")
    public Map<String, Object> asyncDemo(
            @RequestParam(defaultValue = "1") long id) {

        long start = System.currentTimeMillis();

        searchIndexService.updateIndex(id);

        return Map.of(
                "mode", "ASYNC",
                "bookId", id,
                "responseTimeMs",
                System.currentTimeMillis() - start,
                "thread", Thread.currentThread().getName()
        );
    }

    @PostMapping("/self-invocation")
    public Map<String, Object> selfInvocation(
            @RequestParam(defaultValue = "1") long id) {

        long start = System.currentTimeMillis();

        searchIndexService.selfInvocation(id);

        return Map.of(
                "mode", "SELF INVOCATION",
                "bookId", id,
                "responseTimeMs",
                System.currentTimeMillis() - start,
                "thread", Thread.currentThread().getName()
        );
    }
}
