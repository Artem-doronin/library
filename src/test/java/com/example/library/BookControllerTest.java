package com.example.library;

import com.example.library.controller.BookController;
import com.example.library.dto.AuthorDTO;
import com.example.library.dto.BookDTO;
import com.example.library.model.Author;
import com.example.library.model.Book;
import com.example.library.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
public class BookControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @Autowired
    private  ObjectMapper objectMapper;

    @Test
    void getAllBooks_ShouldReturnPageOfBooks() throws Exception {
        // Arrange
        List<BookDTO> books = List.of(createTestBookDTO());
        Page<BookDTO> bookPage = new PageImpl<>(books);
        Pageable pageable = PageRequest.of(0, 10);

        when(bookService.getAllBooks(any())).thenReturn(bookPage);

        // Act & Assert
        mockMvc.perform(get("/api/books")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "title"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Война и мир"));

    }

    private BookDTO createTestBookDTO() {
        return BookDTO.builder()
                .id(1L)
                .title("Война и мир")
                .publicationYear(1869)
                .price(new BigDecimal("100.00"))
                .build();
    }

    @Test
    public void getBookById_ShouldReturnBook() throws Exception {
        // Arrange
        BookDTO bookDTO = createTestBookDTO();
        AuthorDTO authorDTO = AuthorDTO.builder()
                .firstName("bob")
                .build();
        bookDTO.setAuthor(authorDTO);
        when(bookService.getBookById(1L)).thenReturn(bookDTO);

        // Act & Assert
        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Война и мир"))
                .andExpect(jsonPath("$.publicationYear").value(1869))
                .andExpect(jsonPath("$.price").value(100.0))
                .andExpect(jsonPath("$.author").value(authorDTO));

        verify(bookService).getBookById(1L);
    }

    @Test
    void getBookById_NotFound_ShouldReturn404() throws Exception {
        // Arrange
        when(bookService.getBookById(999L))
                .thenThrow(new ResourceNotFoundException("Книга не найдена"));

        // Act & Assert
        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound());

        verify(bookService).getBookById(999L);
    }

    @Test
    public void addBook_ShouldCreateNewBook() throws Exception {
        // Arrange
        Book book = createTestBook();
        BookDTO bookDTO = createTestBookDTO();

        when(bookService.addBook(any(Book.class))).thenReturn(bookDTO);

        // Act & Assert
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(book)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Война и мир"));


    }

    private Book createTestBook() {
        return Book.builder()
                .id(1L)
                .author(new Author())
                .price(new BigDecimal("100.00"))
                .publicationYear(1869)
                .title("Война и мир")
                .build();
    }

    @Test
    void addBook_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Book invalidBook = new Book();
        invalidBook.setTitle(""); // Пустое название

        // Act & Assert
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidBook)))
                .andExpect(status().isBadRequest());

        verify(bookService, never()).addBook(any(Book.class));
    }

    @Test
    void updateBook_ShouldUpdateExistingBook() throws Exception {
        // Arrange
        BookDTO bookDTO = createTestBookDTO();
        when(bookService.updateBook(eq(1L), any(BookDTO.class))).thenReturn(bookDTO);

        // Act & Assert
        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Война и мир"));

        verify(bookService).updateBook(eq(1L), any(BookDTO.class));
    }

    @Test
    void updateBook_NotFound_ShouldReturn404() throws Exception {
        // Arrange
        BookDTO bookDTO = createTestBookDTO();
        when(bookService.updateBook(eq(999L), any(BookDTO.class)))
                .thenThrow(new ResourceNotFoundException("Книга не найдена"));

        // Act & Assert
        mockMvc.perform(put("/api/books/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookDTO)))
                .andExpect(status().isNotFound());

        verify(bookService).updateBook(eq(999L), any(BookDTO.class));
    }

    @Test
    void deleteBook_ShouldDeleteBook() throws Exception {
        // Arrange
        doNothing().when(bookService).deleteBook(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent());

        verify(bookService).deleteBook(1L);
    }

    @Test
    void deleteBook_NotFound_ShouldReturn404() throws Exception {
        // Arrange
        doThrow(new ResourceNotFoundException("Книга не найдена"))
                .when(bookService).deleteBook(999L);

        // Act & Assert
        mockMvc.perform(delete("/api/books/999"))
                .andExpect(status().isNotFound());

        verify(bookService).deleteBook(999L);
    }

}
