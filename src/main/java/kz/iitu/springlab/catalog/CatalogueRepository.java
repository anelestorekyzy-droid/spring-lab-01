package kz.iitu.springlab.catalog;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;

@Repository
public class CatalogueRepository {

    private final JdbcTemplate jdbcTemplate;

    public CatalogueRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Book> search(String query) {

        String keyword = query == null
                ? ""
                : query.trim().toLowerCase(Locale.ROOT);

        String pattern = "%" + keyword + "%";

        return jdbcTemplate.query(
                """
                SELECT id, title, author, year, owner
                FROM books
                WHERE LOWER(title) LIKE ?
                   OR LOWER(author) LIKE ?
                ORDER BY id
                """,
                (rs, rowNum) -> new Book(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("year"),
                        rs.getString("owner")
                ),
                pattern, pattern
        );
    }
}