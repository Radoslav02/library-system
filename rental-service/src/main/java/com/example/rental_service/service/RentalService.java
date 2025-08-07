package com.example.rental_service.service;

import com.example.rental_service.dto.RentalRequest;
import com.example.rental_service.feign.BookClient;
import com.example.rental_service.feign.UserClient;
import com.example.rental_service.model.Rental;
import com.example.rental_service.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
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

    public Rental create(RentalRequest request) {

        String user = userClient.getUsernameById(request.getUserId());
        String book = bookClient.getBookTitleById(request.getBookId());

        Rental rental = Rental.builder()
                .userId(request.getUserId())
                .bookId(request.getBookId())
                .rentalDate(LocalDate.now())
                .build();

        return rentalRepository.save(rental);
    }
}