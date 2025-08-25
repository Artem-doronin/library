package com.example.library.controller;

import com.example.library.model.Author;
import com.example.library.model.Book;
import com.example.library.service.AuthorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/authors")
public class AuthorController {
private final AuthorService authorService;

    @PostMapping
    public ResponseEntity<Author> addBook(@RequestBody Author author) {
        Author authorServiceAuthor = authorService.createAuthor(author);
        return ResponseEntity.status(HttpStatus.CREATED).body(authorServiceAuthor);
    }
}

