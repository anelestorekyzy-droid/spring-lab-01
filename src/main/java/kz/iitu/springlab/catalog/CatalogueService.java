package kz.iitu.springlab.catalog;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogueService {

    private static final Logger log =
            LoggerFactory.getLogger(CatalogueService.class);

    private final CatalogueRepository repository;

    public CatalogueService(CatalogueRepository repository) {
        this.repository = repository;
    }

    @Cacheable(
            cacheNames = "books",
            key = "#p0 == null ? '' : #p0.trim().toLowerCase(T(java.util.Locale).ROOT)"
    )
    public List<Book> search(String query) {

        log.info("CACHE MISS: searching books for '{}'", query);

        return repository.search(query);
    }
}