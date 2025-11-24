package com.example.rental_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class SendOverdueRequest {
    @NotNull
    @Positive
    private Long rentalId;

    @NotNull
    @Email
    private String email;
}
