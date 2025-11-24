package com.example.rental_service.service;

import com.example.rental_service.dto.RentalRequest;
import com.example.rental_service.exception.BookServiceUnavailableException;
import com.example.rental_service.exception.UserServiceUnavailableException;
import com.example.rental_service.feign.BookClient;
import com.example.rental_service.feign.UserClient;
import com.example.rental_service.model.Rental;
import com.example.rental_service.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RentalService {

    private final RentalRepository rentalRepository;
    private final UserClient userClient;
    private final BookClient bookClient;

    public List<Rental> getAll() {
        return rentalRepository.findAll();
    }

    @CircuitBreaker(name = "userService", fallbackMethod = "createUserFallback")
    public Rental create(RentalRequest request) {
        userClient.getUsernameById(request.getUserId());
        return createAfterUserValidated(request);
    }

    @CircuitBreaker(name = "bookService", fallbackMethod = "createBookFallback")
    protected Rental createAfterUserValidated(RentalRequest request) {
        bookClient.getBookTitleById(request.getBookId());
        Boolean available = bookClient.isAvailable(request.getBookId());
        if (available == null || !available) {
            throw new IllegalArgumentException("Book is not available for rental");
        }
        bookClient.setAvailability(request.getBookId(), false);
        Rental rental = Rental.builder()
                .userId(request.getUserId())
                .bookId(request.getBookId())
                .rentalDate(LocalDate.now())
                .dueDate(LocalDate.now().plusMonths(1))
                .returned(false)
                .build();
        return rentalRepository.save(rental);
    }

    protected Rental createUserFallback(RentalRequest request, Throwable ex) {
        throw new UserServiceUnavailableException("User service unavailable: " + ex.getMessage());
    }
    protected Rental createBookFallback(RentalRequest request, Throwable ex) {
        throw new BookServiceUnavailableException("Book service unavailable: " + ex.getMessage());
    }

    @CircuitBreaker(name = "bookService", fallbackMethod = "returnBookFallback")
    public Rental returnRental(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new RuntimeException("Rental not found"));
        if (Boolean.TRUE.equals(rental.getReturned())) {
            return rental;
        }
        rental.setReturned(true);
        rentalRepository.save(rental);
        try {
            bookClient.setAvailability(rental.getBookId(), true);
        } catch (Exception e) {
            System.out.println("Failed to set book availability back to true: " + e.getMessage());
        }
        return rental;
    }

    protected Rental returnBookFallback(Long rentalId, Throwable ex) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new RuntimeException("Rental not found"));
        if (!Boolean.TRUE.equals(rental.getReturned())) {
            rental.setReturned(true);
            rentalRepository.save(rental);
        }
        throw new BookServiceUnavailableException("Book service unavailable during return: " + ex.getMessage());
    }
}