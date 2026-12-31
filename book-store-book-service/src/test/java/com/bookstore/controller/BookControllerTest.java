package com.bookstore.controller;

import com.bookstore.entity.Book;
import com.bookstore.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private BookService bookService;

    @Test
    void returnsBookForRequestedId() throws Exception {
        Book book = new Book(42L, "Dune", "Frank Herbert", 12.5, "9780441172719", "Sci-Fi", 5);
        when(bookService.getBookById(42L)).thenReturn(book);

        mvc.perform(get("/books/{id}", 42))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.title").value("Dune"))
                .andExpect(jsonPath("$.stockQuantity").value(5));
    }

    @Test
    void returnsEmptyNotFoundForMissingBook() throws Exception {
        when(bookService.getBookById(99L)).thenReturn(null);

        mvc.perform(get("/books/{id}", 99))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));

        verify(bookService).getBookById(99L);
    }

    @Test
    void rejectsNonPositivePriceBeforeCallingService() throws Exception {
        mvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON).content("""
                {
                  "title": "Dune", "author": "Frank Herbert", "price": 0,
                  "isbn": "9780441172719", "genre": "Sci-Fi", "stockQuantity": 5
                }
                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookService);
    }
}
