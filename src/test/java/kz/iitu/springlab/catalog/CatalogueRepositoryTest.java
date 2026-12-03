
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

class CatalogueRepositoryTest {

    private JdbcTemplate jdbcTemplate;
    private CatalogueRepository repository;

    @BeforeEach
    void setUp() {

        jdbcTemplate = mock(JdbcTemplate.class);
        repository = new CatalogueRepository(jdbcTemplate);
    }

    @Test
    void shouldSearchByKeyword() {

        Book book = new Book(
                1L, "Effective Java",
                "Joshua Bloch", 2018, "admin"
        );

        when(jdbcTemplate.query(
                anyString(),
                any(RowMapper.class),
                eq("%java%"),
                eq("%java%")
        )).thenReturn(List.of(book));

        assertEquals(List.of(book), repository.search("Java"));
    }

    @Test
    void shouldNormalizeSearchQuery() {

        when(jdbcTemplate.query(
                anyString(),
                any(RowMapper.class),
                eq("%java%"),
                eq("%java%")
        )).thenReturn(List.of());

        assertTrue(repository.search("  JAVA  ").isEmpty());

        verify(jdbcTemplate).query(
                anyString(),
                any(RowMapper.class),
                eq("%java%"),
                eq("%java%")
        );
    }

    @Test
    void shouldHandleNullQuery() {

        when(jdbcTemplate.query(
                anyString(),
                any(RowMapper.class),
                eq("%%"),
                eq("%%")
        )).thenReturn(List.of());

        assertTrue(repository.search(null).isEmpty());

        verify(jdbcTemplate).query(
                anyString(),
                any(RowMapper.class),
                eq("%%"),
                eq("%%")
        );
    }

    @Test
    void shouldMapSearchResult() throws Exception {

        ResultSet rs = mock(ResultSet.class);

        when(rs.getLong("id")).thenReturn(1L);
        when(rs.getString("title")).thenReturn("Effective Java");
        when(rs.getString("author")).thenReturn("Joshua Bloch");
        when(rs.getInt("year")).thenReturn(2018);
        when(rs.getString("owner")).thenReturn("admin");

        when(jdbcTemplate.query(
                anyString(),
                any(RowMapper.class),
                eq("%java%"),
                eq("%java%")
        )).thenAnswer(invocation -> {

            RowMapper<Book> mapper = invocation.getArgument(1);

            return List.of(mapper.mapRow(rs, 0));
        });

        Book result = repository.search("Java").get(0);

        assertEquals(1L, result.id());
        assertEquals("Effective Java", result.title());
        assertEquals("Joshua Bloch", result.author());
        assertEquals(2018, result.year());
        assertEquals("admin", result.owner());
    }
}
