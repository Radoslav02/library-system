package com.example.rental_service.dto;

import lombok.Data;

@Data
public class UserInfo {
    private Long id;
    private String username;
    private String role;
    private String email;
}
