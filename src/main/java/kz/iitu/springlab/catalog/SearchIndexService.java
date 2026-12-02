package kz.iitu.springlab.catalog;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;

@Service
public class SearchIndexService {

    private static final Logger log =
            LoggerFactory.getLogger(SearchIndexService.class);

    private final Map<Long, String> searchIndex =
            new ConcurrentHashMap<>();

    @Async("searchIndexExecutor")
    public CompletableFuture<Void> updateIndex(Book book) {

        log.info("INDEX UPDATE START: book={}, thread={}",
                book.title(),
                Thread.currentThread().getName());

        String indexedText =
                (book.title() + " " + book.author())
                        .toLowerCase(Locale.ROOT);

        searchIndex.put(book.id(), indexedText);

        log.info("INDEX UPDATE COMPLETE: book={}, thread={}",
                book.title(),
                Thread.currentThread().getName());

        return CompletableFuture.completedFuture(null);
    }

    public Map<Long, String> getSearchIndex() {
        return Map.copyOf(searchIndex);
    }
    @Async("searchIndexExecutor")
    public CompletableFuture<Void> removeIndex(long id) {

        searchIndex.remove(id);

        log.info("INDEX REMOVE COMPLETE: id={}, thread={}",
                id,
                Thread.currentThread().getName());

        return CompletableFuture.completedFuture(null);
    }
}