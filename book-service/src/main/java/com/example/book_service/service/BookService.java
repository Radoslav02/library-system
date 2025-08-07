package com.example.book_service.service;

import com.example.book_service.dto.BookRequest;
import com.example.book_service.feign.UserClient;
import com.example.book_service.model.Book;
import com.example.book_service.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final UserClient userClient;
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book addBook(BookRequest request) {
        // Primer poziva Feign klijenta
        String username = userClient.getUsernameById(request.getUserId());
        System.out.println("User who added book: " + username);

        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .userId(request.getUserId())
                .build();
        return bookRepository.save(book);
    }
    public String getBookTitleById(Long id) {
        return bookRepository.findById(id)
                .map(Book::getTitle)
                .orElseThrow(() -> new RuntimeException("Book not found"));
    }
}