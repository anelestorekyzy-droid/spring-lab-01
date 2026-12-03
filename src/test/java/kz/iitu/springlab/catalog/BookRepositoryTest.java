package kz.iitu.springlab.catalog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class BookRepositoryTest {

    private JdbcTemplate jdbcTemplate;
    private BookRepository repository;

    private final Book book = new Book(
            1L, "Effective Java",
            "Joshua Bloch", 2018, "admin"
    );

    @BeforeEach
    void setUp() {
        jdbcTemplate = mock(JdbcTemplate.class);
        repository = new BookRepository(jdbcTemplate);
    }

    @Test
    void shouldFindAllBooks() {

        when(jdbcTemplate.query(
                eq("SELECT * FROM books ORDER BY id"),
                any(RowMapper.class)
        )).thenReturn(List.of(book));

        assertEquals(List.of(book), repository.findAll());
    }

    @Test
    void shouldFindBookById() {

        when(jdbcTemplate.query(
                eq("SELECT * FROM books WHERE id = ?"),
                any(RowMapper.class),
                eq(1L)
        )).thenReturn(List.of(book));

        assertEquals(book, repository.findById(1L).orElseThrow());
    }

    @Test
    void shouldReturnEmptyWhenBookNotFound() {

        when(jdbcTemplate.query(
                eq("SELECT * FROM books WHERE id = ?"),
                any(RowMapper.class),
                eq(99L)
        )).thenReturn(List.of());

        assertTrue(repository.findById(99L).isEmpty());
    }

    @Test
    void shouldInsertNewBook() {

        when(jdbcTemplate.queryForObject(
                anyString(),
                eq(Long.class),
                eq("Java Basics"),
                eq("Test Author"),
                eq(2026),
                eq("admin")
        )).thenReturn(6L);

        Book saved = repository.save(new Book(
                null, "Java Basics",
                "Test Author", 2026, "admin"
        ));

        assertEquals(6L, saved.id());
        assertEquals("Java Basics", saved.title());
        assertEquals("admin", saved.owner());
    }

    @Test
    void shouldUpdateExistingBook() {

        when(jdbcTemplate.update(
                anyString(),
                eq(book.title()),
                eq(book.author()),
                eq(book.year()),
                eq(book.owner()),
                eq(book.id())
        )).thenReturn(1);

        assertEquals(book, repository.save(book));

        verify(jdbcTemplate).update(
                contains("UPDATE books"),
                eq(book.title()),
                eq(book.author()),
                eq(book.year()),
                eq(book.owner()),
                eq(book.id())
        );
    }

    @Test
    void shouldDeleteBook() {

        when(jdbcTemplate.update(
                "DELETE FROM books WHERE id = ?", 1L
        )).thenReturn(1);

        assertTrue(repository.deleteById(1L));
    }

    @Test
    void shouldReturnFalseWhenDeleteFails() {

        when(jdbcTemplate.update(
                "DELETE FROM books WHERE id = ?", 99L
        )).thenReturn(0);

        assertFalse(repository.deleteById(99L));
    }

    @Test
    void shouldMapDatabaseRow() throws Exception {

        ResultSet rs = mock(ResultSet.class);

        when(rs.getLong("id")).thenReturn(1L);
        when(rs.getString("title")).thenReturn("Effective Java");
        when(rs.getString("author")).thenReturn("Joshua Bloch");
        when(rs.getInt("year")).thenReturn(2018);
        when(rs.getString("owner")).thenReturn("admin");

        when(jdbcTemplate.query(
                eq("SELECT * FROM books ORDER BY id"),
                any(RowMapper.class)
        )).thenAnswer(invocation -> {

            RowMapper<Book> mapper = invocation.getArgument(1);

            return List.of(mapper.mapRow(rs, 0));
        });

        assertEquals(book, repository.findAll().get(0));
    }
}
