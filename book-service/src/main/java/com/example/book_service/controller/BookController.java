package com.example.book_service.controller;

import com.example.book_service.dto.BookRequest;
import com.example.book_service.model.Book;
import com.example.book_service.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping("/getAll")
    public List<Book> getBooks() {
        return bookService.getAllBooks();
    }

    @PostMapping("/addBook")
    public Book addBook(@RequestBody BookRequest request) {
        return bookService.addBook(request);
    }

    @GetMapping("/{id}")
    public String getBookById(@PathVariable Long id) {
        return bookService.getBookTitleById(id);
    }

}