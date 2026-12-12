package se.linda.library.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.linda.library.dto.response.BookResponse;
import se.linda.library.exception.DuplicateItemException;
import se.linda.library.exception.ItemNotFoundException;
import se.linda.library.mapper.BookMapper;
import se.linda.library.model.entity.Book;
import se.linda.library.model.enums.BookFormat;
import se.linda.library.service.BookService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

    public BookResponse makeResponse() {
        return new BookResponse(1L, "The Hobbit", List.of(), "English", null, null,
                List.of("Tolkien"), BookFormat.PRINT_BOOK, null, List.of(), null, null);
    }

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

    @Test
    public void update_shouldReturn200AndBook() throws Exception {
        Book book = new Book();
        BookResponse response = makeResponse();
        when(bookService.update(eq(1L), any(), eq(false))).thenReturn(book);
        when(bookMapper.toResponse(book)).thenReturn(response);

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("The Hobbit"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    public void update_shouldPassAllowDuplicateTrue() throws Exception {
        when(bookService.update(eq(1L), any(), eq(true))).thenReturn(new Book());
        mockMvc.perform(put("/api/books/1?allowDuplicate=true")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
        verify(bookService).update(eq(1L), any(), eq(true));
    }

    @Test
    public void update_shouldReturn400_whenTitleIsBlank() throws Exception {
        String jsonWithoutTitle = """
                    {"title":"","language":"English",
                        "author":["Tolkien"],"bookFormat":"Bok"}
                """;

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonWithoutTitle))
                .andExpect(status().isBadRequest());

        verify(bookService, never()).update(any(), any(), anyBoolean());
    }

    @Test
    public void update_shouldReturn404_whenBookDoesNotExist() throws Exception {
        when(bookService.update(eq(99L), any(), eq(false))).thenThrow(new ItemNotFoundException("Book with id 99 not found"));

        mockMvc.perform(put("/api/books/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book with id 99 not found"));
    }

    @Test
    public void update_shouldReturn409_whenDuplicate() throws Exception {
        when(bookService.update(eq(1L), any(), eq(false))).thenThrow(new DuplicateItemException("Book already exists (id 5)"));

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Book already exists (id 5)"));
    }
}
