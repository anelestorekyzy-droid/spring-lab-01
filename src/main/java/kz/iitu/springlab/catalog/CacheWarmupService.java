package kz.iitu.springlab.catalog;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CacheWarmupService {

    private static final Logger log =
            LoggerFactory.getLogger(CacheWarmupService.class);

    private final CatalogueService catalogueService;

    public CacheWarmupService(
            CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @Scheduled(fixedDelay = 300000, initialDelay = 10000)
    public void warmUpCache() {

        long start = System.currentTimeMillis();

        log.info("CACHE WARM-UP START: thread={}",
                Thread.currentThread().getName());

        List<String> queries = List.of(
                "Java",
                "Spring",
                "Clean"
        );

        for (String query : queries) {

            List<Book> books =
                    catalogueService.search(query);

            log.info("CACHE WARM-UP: query={}, books={}",
                    query, books.size());
        }

        long duration =
                System.currentTimeMillis() - start;

        log.info("CACHE WARM-UP COMPLETE: duration={} ms",
                duration);
    }
}