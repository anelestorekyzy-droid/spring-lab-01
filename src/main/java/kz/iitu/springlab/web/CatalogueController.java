package kz.iitu.springlab.web;

import kz.iitu.springlab.catalog.Book;
import kz.iitu.springlab.catalog.CatalogueService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalogue")
public class CatalogueController {

    private final CatalogueService catalogueService;

    public CatalogueController(
            CatalogueService catalogueService) {

        this.catalogueService = catalogueService;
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
}