package com.example.book_service.service;

import com.example.book_service.dto.BookRequest;
import com.example.book_service.model.Book;
import com.example.book_service.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book addBook(BookRequest request) {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            throw new SecurityException("Only ADMIN users can add books");
        }

        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .userId(request.getUserId())
                .available(true)
                .build();
        return bookRepository.save(book);
    }

    public Boolean isAvailable(Long id) {
        return bookRepository.findById(id)
                .map(Book::getAvailable)
                .orElse(false);
    }

    public void setAvailability(Long id, boolean available) {
        bookRepository.findById(id).ifPresent(b -> {
            b.setAvailable(available);
            bookRepository.save(b);
        });
    }
    public String getBookTitleById(Long id) {
        return bookRepository.findById(id)
                .map(Book::getTitle)
                .orElseThrow(() -> new RuntimeException("Book not found"));
    }
}