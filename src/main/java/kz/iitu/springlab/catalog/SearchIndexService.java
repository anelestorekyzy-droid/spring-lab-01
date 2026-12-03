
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

    private final BookRepository repository;

    public SearchIndexService(BookRepository repository) {
        this.repository = repository;
    }

    @Async("searchIndexExecutor")
    public CompletableFuture<Void> updateIndex(long bookId) {

        long start = System.currentTimeMillis();

        log.info("INDEX UPDATE START: id={}, thread={}",
                bookId, Thread.currentThread().getName());

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return CompletableFuture.failedFuture(e);
        }

        repository.findById(bookId).ifPresent(book -> {
            String indexedText =
                    (book.title() + " " + book.author())
                            .toLowerCase(Locale.ROOT);

            searchIndex.put(bookId, indexedText);
        });

        log.info("INDEX UPDATE COMPLETE: id={}, thread={}, duration={} ms",
                bookId,
                Thread.currentThread().getName(),
                System.currentTimeMillis() - start);

        return CompletableFuture.completedFuture(null);
    }

    public void selfInvocation(long bookId) {

        log.info("SELF INVOCATION: thread={}",
                Thread.currentThread().getName());

        this.updateIndex(bookId).join();
    }

    public Map<Long, String> getSearchIndex() {
        return Map.copyOf(searchIndex);
    }

    @Async("searchIndexExecutor")
    public CompletableFuture<Void> removeIndex(long id) {

        searchIndex.remove(id);

        log.info("INDEX REMOVE COMPLETE: id={}, thread={}",
                id, Thread.currentThread().getName());

        return CompletableFuture.completedFuture(null);
    }
}
