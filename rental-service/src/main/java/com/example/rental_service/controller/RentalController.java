package com.example.rental_service.controller;

import com.example.rental_service.dto.RentalRequest;
import com.example.rental_service.feign.BookClient;
import com.example.rental_service.model.Rental;
import com.example.rental_service.service.RentalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;
    private final BookClient bookClient;

    @GetMapping
    public List<Rental> getAll() {
        return rentalService.getAll();
    }

    @PostMapping
    public Rental create(@Valid @RequestBody RentalRequest request) {
        return rentalService.create(request);
    }

    @GetMapping("/book-title/{id}")
    public ResponseEntity<String> getBookTitle(@PathVariable Long id) {
        return ResponseEntity.ok(bookClient.getBookTitleById(id));
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<Rental> returnRental(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return ResponseEntity.status(403).build();
        }
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            return ResponseEntity.status(403).build();
        }
        Rental rental = rentalService.returnRental(id);
        return ResponseEntity.ok(rental);
    }
}