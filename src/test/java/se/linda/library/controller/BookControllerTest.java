package se.linda.library.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.linda.library.exception.DuplicateItemException;
import se.linda.library.mapper.BookMapper;
import se.linda.library.model.entity.Book;
import se.linda.library.service.BookService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(BookController.class)
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private BookMapper bookMapper;

    private final String json = """
            {"title":"The Hobbit","language":"English",
            "author":["Tolkien"],"bookFormat":"Bok"}
            """;

    @Test
    public void save_shouldReturn409_whenDuplicate() throws Exception {
        doThrow(new DuplicateItemException("Book already exists (id 5)"))
                .when(bookService).checkNotDuplicate(any(), any(), any());

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Book already exists (id 5)"));

        verify(bookMapper, never()).toEntity(any());
        verify(bookService, never()).save(any());
    }

    @Test
    public void save_shouldSave_whenAllowDuplicateIsTrue() throws Exception {
        Book book = new Book();
        when(bookMapper.toEntity(any())).thenReturn(book);

        mockMvc.perform(post("/api/books?allowDuplicate=true")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        verify(bookService, never()).checkNotDuplicate(any(), any(), any());
        verify(bookService).save(book);
    }

    @Test
    public void save_shouldSave_whenBookIsNew() throws Exception {
        Book book = new Book();
        when(bookMapper.toEntity(any())).thenReturn(book);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());

        verify(bookService).checkNotDuplicate(any(), any(), any());
        verify(bookService).save(book);
    }
}
