package com.example.library.service;

import com.example.library.ResourceNotFoundException;
import com.example.library.dto.BookDTO;
import com.example.library.model.Author;
import com.example.library.model.Book;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public Page<BookDTO> getAllBooks(Pageable pageable) {
        Page<Book> books = bookRepository.findAll(pageable);
        return books.map(BookDTO::fromEntity);
    }

    public BookDTO getBookById(Long id) {
        Book book = bookRepository.findById(id).orElseThrow(()
                -> new ResourceNotFoundException("Книга не найдена"));
        return BookDTO.fromEntity(book);
    }

    public BookDTO addBook(Book book) {
        bookRepository.save(book);
        return BookDTO.fromEntity(book);
    }

    public BookDTO updateBook(Long id, BookDTO bookDetails) {
        Book book = bookRepository.findById(id).orElseThrow(()
                -> new ResourceNotFoundException("Книга не найдена"));
        Author author = authorRepository.findById(bookDetails.getId()).orElseThrow(()
                -> new ResourceNotFoundException("Автор не найден"));
        book.setTitle(bookDetails.getTitle());
        book.setAuthor(author);
        book.setPrice(bookDetails.getPrice());
        book.setPublicationYear(bookDetails.getPublicationYear());
        bookRepository.save(book);
        return BookDTO.fromEntity(book);
    }

    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id).orElseThrow(()
                -> new ResourceNotFoundException("Книга не найдена"));
        bookRepository.delete(book);
    }
}
