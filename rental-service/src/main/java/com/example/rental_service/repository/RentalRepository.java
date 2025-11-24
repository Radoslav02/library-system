package com.example.rental_service.repository;


import com.example.rental_service.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalRepository extends JpaRepository<Rental, Long> {
	java.util.List<Rental> findByDueDateBeforeAndReturnedFalse(java.time.LocalDate date);
}