package kz.iitu.springlab.web;

import kz.iitu.springlab.catalog.Book;
import kz.iitu.springlab.catalog.BookService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookRestController.class)
@WithMockUser(username = "admin", roles = "ADMIN")
class BookRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService service;

    private final Book book = new Book(
            1L, "Clean Code", "Robert Martin", 2008, "admin"
    );

    private final Book secondBook = new Book(
            2L, "Effective Java", "Joshua Bloch", 2018, "admin"
    );

    private final String validJson = """
            {
              "title": "Clean Code",
              "author": "Robert Martin",
              "year": 2008
            }
            """;

    @Test
    void shouldReturn200ForExistingBook() throws Exception {

        when(service.findById(1L))
                .thenReturn(Optional.of(book));

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Clean Code"));
    }

    @Test
    void shouldReturn404ForMissingBook() throws Exception {

        when(service.findById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title")
                        .value("Book Not Found"))
                .andExpect(jsonPath("$.status")
                        .value(404));
    }

    @Test
    void shouldReturn400ForInvalidBook() throws Exception {

        String invalidJson = """
                {
                  "title": "",
                  "author": "",
                  "year": 500
                }
                """;

        mockMvc.perform(post("/api/books")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(service, never()).create(any());
    }

    @Test
    void shouldReturnAllBooks() throws Exception {

        when(service.findAll(null))
                .thenReturn(List.of(book, secondBook));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title")
                        .value("Clean Code"));
    }

    @Test
    void shouldFilterAndLimitBooks() throws Exception {

        when(service.findAll("Robert"))
                .thenReturn(List.of(book));

        mockMvc.perform(get("/api/books")
                        .param("author", "Robert")
                        .param("limit", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].author")
                        .value("Robert Martin"));

        verify(service).findAll("Robert");
    }

    @Test
    void shouldCreateBook() throws Exception {

        when(service.create(any(Book.class)))
                .thenReturn(book);

        mockMvc.perform(post("/api/books")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location", "/api/books/1"))
                .andExpect(jsonPath("$.title")
                        .value("Clean Code"));

        verify(service).create(any(Book.class));
    }

    @Test
    void shouldUpdateExistingBook() throws Exception {

        Book updated = new Book(
                1L, "Updated Book",
                "Robert Martin", 2026, "admin"
        );

        when(service.update(eq(1L), any(Book.class)))
                .thenReturn(Optional.of(updated));

        String json = """
                {
                  "title": "Updated Book",
                  "author": "Robert Martin",
                  "year": 2026
                }
                """;

        mockMvc.perform(put("/api/books/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Updated Book"))
                .andExpect(jsonPath("$.year")
                        .value(2026));
    }

    @Test
    void shouldReturn404WhenUpdatingMissingBook()
            throws Exception {

        when(service.update(eq(999L), any(Book.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/books/999")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteExistingBook() throws Exception {

        when(service.delete(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/books/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    void shouldReturn404WhenDeletingMissingBook()
            throws Exception {

        when(service.delete(999L)).thenReturn(false);

        mockMvc.perform(delete("/api/books/999")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnBookStatistics() throws Exception {

        when(service.findAll(null))
                .thenReturn(List.of(book, secondBook));

        mockMvc.perform(get("/api/books/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2))
                .andExpect(jsonPath("$.earliestYear")
                        .value(2008))
                .andExpect(jsonPath("$.latestYear")
                        .value(2018));
    }

    @Test
    void shouldReturnZeroStatisticsForEmptyCatalogue()
            throws Exception {

        when(service.findAll(null))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/books/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0))
                .andExpect(jsonPath("$.earliestYear").value(0))
                .andExpect(jsonPath("$.latestYear").value(0));
    }
}