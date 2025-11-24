package com.example.rental_service.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "book-service")
public interface BookClient {
    @GetMapping("/books/{id}")
    String getBookTitleById(@PathVariable("id") Long id);

    @GetMapping("/books/{id}/available")
    Boolean isAvailable(@PathVariable("id") Long id);

    @PostMapping("/books/{id}/availability")
    void setAvailability(@PathVariable("id") Long id, @RequestParam boolean available);
}