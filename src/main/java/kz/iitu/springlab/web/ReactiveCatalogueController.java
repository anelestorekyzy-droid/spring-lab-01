package kz.iitu.springlab.web;

import kz.iitu.springlab.catalog.Book;
import kz.iitu.springlab.catalog.CatalogueService;

import org.springframework.web.bind.annotation.*;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@RestController
@RequestMapping("/api/reactive")
public class ReactiveCatalogueController {

    private final CatalogueService catalogueService;

    public ReactiveCatalogueController(
            CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping("/search")
    public Mono<List<Book>> search(
            @RequestParam(defaultValue = "") String query) {

        return Mono.fromCallable(
                        () -> catalogueService.search(query))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @GetMapping("/books")
    public Flux<Book> books() {

        return Mono.fromCallable(
                        () -> catalogueService.search(""))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }
}