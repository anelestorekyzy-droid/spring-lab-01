package kz.iitu.springlab.catalog;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class BookRepository {

    private final JdbcTemplate jdbcTemplate;

    public BookRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Book> mapper = (rs, rowNum) ->
            new Book(
                    rs.getLong("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getInt("year"),
                    rs.getString("owner")
            );

    public List<Book> findAll() {
        return jdbcTemplate.query(
                "SELECT * FROM books ORDER BY id",
                mapper
        );
    }

    public Optional<Book> findById(long id) {
        return jdbcTemplate.query(
                "SELECT * FROM books WHERE id = ?",
                mapper,
                id
        ).stream().findFirst();
    }

    public Book save(Book book) {

        if (book.id() == null) {

            Long id = jdbcTemplate.queryForObject(
                    """
                    INSERT INTO books
                    (title, author, year, owner)
                    VALUES (?, ?, ?, ?)
                    RETURNING id
                    """,
                    Long.class,
                    book.title(),
                    book.author(),
                    book.year(),
                    book.owner()
            );

            return new Book(
                    id,
                    book.title(),
                    book.author(),
                    book.year(),
                    book.owner()
            );
        }

        jdbcTemplate.update(
                """
                UPDATE books
                SET title = ?, author = ?,
                    year = ?, owner = ?
                WHERE id = ?
                """,
                book.title(),
                book.author(),
                book.year(),
                book.owner(),
                book.id()
        );

        return book;
    }

    public boolean deleteById(long id) {
        return jdbcTemplate.update(
                "DELETE FROM books WHERE id = ?",
                id
        ) > 0;
    }
}