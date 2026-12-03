package kz.iitu.springlab.catalog;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository repository;
    private final SearchIndexService searchIndexService;

    public BookService(
            BookRepository repository,
            SearchIndexService searchIndexService) {

        this.repository = repository;
        this.searchIndexService = searchIndexService;
    }

    public List<Book> findAll(String author) {
        List<Book> allBooks = repository.findAll();

        if (author == null || author.isBlank()) {
            return allBooks;
        }

        return allBooks.stream()
                .filter(book -> book.author().toLowerCase()
                        .contains(author.toLowerCase()))
                .toList();
    }

    public Optional<Book> findById(long id) {
        return repository.findById(id);
    }

    @CacheEvict(cacheNames = "books", allEntries = true)
    public Book create(Book book) {

        Authentication auth =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        String username = auth.getName();

        Book newBook = new Book(
                null,
                book.title(),
                book.author(),
                book.year(),
                username
        );

        Book saved = repository.save(newBook);

        searchIndexService.updateIndex(saved.id());

        return saved;
    }

    @CacheEvict(cacheNames = "books", allEntries = true)
    @PreAuthorize("hasRole('ADMIN') or @bookSecurity.isOwner(#p0, authentication.name)")
    public Optional<Book> update(long id, Book book) {

        return repository.findById(id).map(existing -> {

            Book updated = new Book(
                    id,
                    book.title(),
                    book.author(),
                    book.year(),
                    existing.owner()
            );

            Book saved = repository.save(updated);

            searchIndexService.updateIndex(saved.id());

            return saved;
        });
    }

    @CacheEvict(cacheNames = "books", allEntries = true)
    @PreAuthorize("hasRole('ADMIN') or @bookSecurity.isOwner(#p0, authentication.name)")
    public boolean delete(long id) {

        boolean removed = repository.deleteById(id);

        if (removed) {
            searchIndexService.removeIndex(id);
        }

        return removed;
    }
}